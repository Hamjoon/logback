package ch.qos.logback.core.util;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class TimeUtil_computeStartOfNextSecond_Test {

    /**
     * Runs once before all tests.  Here we simply record the default time‑zone so
     * that we can restore it after the suite finishes – this prevents flaky
     * behaviour when the test runner is executed in an environment with a
     * non‑UTC default zone.
     */
    private static TimeZone originalDefaultTimeZone;

    @BeforeAll
    static void setupBeforeAll() {
        originalDefaultTimeZone = TimeZone.getDefault();
        // For deterministic results we force the default zone to UTC.
        // The production code uses Calendar.getInstance() which respects the
        // default zone, so fixing it makes the expected timestamps stable.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone to avoid side‑effects on other tests.
        TimeZone.setDefault(originalDefaultTimeZone);
    }

    /**
     * Supplies the test data extracted from the JSON specification.
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>the input {@code now} value (milliseconds since epoch)</li>
     *   <li>the expected result (start of the next second)</li>
     *   <li>a human‑readable description – used as the assertion message</li>
     * </ul>
     */
    private static Stream<Arguments> computeStartOfNextSecondCases() {
        return Stream.of(// Typical timestamp with milliseconds
        Arguments.of(1672576496789L, 1672576497000L, "Typical timestamp with milliseconds; rounds up to next second (2023-01-01T12:34:57.000Z)"), // Exact second boundary
        Arguments.of(1672576496000L, 1672576497000L, "Exact second boundary; next second start should be one second later"), // Just before a minute rollover
        Arguments.of(1672576499999L, 1672576500000L, "Just before a minute rollover (12:34:59.999) → 12:35:00.000"), // Just before an hour rollover
        Arguments.of(1672576799999L, 1672576800000L, "Just before an hour rollover (12:59:59.999) → 13:00:00.000"), // Just before a day rollover
        Arguments.of(1672617599999L, 1672617600000L, "Just before a day rollover (23:59:59.999 on 2023‑01‑01) → start of next day"), // Leap‑year edge case
        Arguments.of(1582934399999L, 1582934400000L, "Leap‑year edge case: 2020‑02‑28 23:59:59.999 → 2020‑02‑29 00:00:00.000"), // Non‑leap‑year edge case
        Arguments.of(1551398399999L, 1551398400000L, "Non‑leap‑year edge case: 2019‑02‑28 23:59:59.999 → 2019‑03‑01 00:00:00.000"), // Negative timestamp (‑1 ms)
        Arguments.of(-1L, 0L, "Negative timestamp (1 ms before epoch) → epoch (0 ms)"), // Epoch itself
        Arguments.of(0L, 1000L, "Timestamp at the Unix epoch (0 ms) → start of next second (1000 ms)"), // Exact second boundary on 2021‑01‑01
        Arguments.of(1609459200000L, 1609459201000L, "Exact second boundary on 2021‑01‑01T00:00:00.000Z"), // Mid‑second timestamp (500 ms)
        Arguments.of(1609459200500L, 1609459201000L, "Mid‑second timestamp (500 ms) → start of following second"), // Exactly one second before epoch
        Arguments.of(-1000L, 0L, "Exactly one second before epoch → epoch (0 ms)"), // Negative timestamp not aligned to a second (‑500 ms)
        Arguments.of(-500L, 0L, "Negative timestamp not aligned to a second (‑500 ms) → epoch (0 ms)"), // Far‑future timestamp (year 9999)
        Arguments.of(253402300799000L, 253402300800000L, "Far‑future timestamp: 9999‑12‑31T23:59:59.000Z → 10000‑01‑01T00:00:00.000Z"), // Close to Long.MAX_VALUE (still safe)
        Arguments.of(9223372036854773807L, 9223372036854774000L, "Timestamp close to Long.MAX_VALUE; clears ms and adds one second"));
    }

    /**
     * Verifies the normal behaviour when the supplied instant is *not* aligned
     * to a second boundary.  The expected value is the next whole second,
     * expressed in milliseconds since the epoch.
     */
    @Test
    void testComputeStartOfNextSecond_regularInstant() {
        // 2006‑11‑20 18:05:17.522 UTC  (the same moment used in the original Logback test)
        long now = 1164042317522L;
        // 2006‑11‑20 18:05:18.000 UTC
        long expected = 1164042318000L;
        long actual = TimeUtil.computeStartOfNextSecond(now);
        // The difference should be exactly the milliseconds needed to reach the next second.
        assertEquals(expected - now, 478L);
        // The method must return the absolute timestamp of the next second.
        assertEquals(expected, actual);
    }

    /**
     * When the supplied instant already lies on a second boundary, the method
     * should return the *next* second (i.e. now + 1000 ms), not the same instant.
     */
    @Test
    void testComputeStartOfNextSecond_onBoundary() {
        // 2022‑01‑01 12:00:00.000 UTC
        long now = 1641038400000L;
        // exactly one second later
        long expected = now + 1000L;
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(1000L, actual - now);
        assertEquals(expected, actual);
    }

    /**
     * Edge case: the supplied instant is the maximum value representable by a
     * signed 64‑bit long.  Adding one second would overflow, so the method
     * should behave like {@link Calendar} does – it wraps around to a negative
     * value.  The test merely ensures that no exception is thrown and that the
     * result is consistent with a direct Calendar manipulation.
     */
    @Test
    void testComputeStartOfNextSecond_nearLongMax() {
        // a value close to the upper bound
        long now = Long.MAX_VALUE - 500L;
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.SECOND, 1);
        long expected = cal.getTime().getTime();
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual);
    }

    /**
     * Parameterised test that iterates over all cases defined in
     * {@link #computeStartOfNextSecondCases()}.
     *
     * @param now         input instant in milliseconds since epoch
     * @param expected    expected start‑of‑next‑second instant
     * @param description textual description used as the assertion message
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("computeStartOfNextSecondCases")
    void testComputeStartOfNextSecond_parameterised(long now, long expected, String description) {
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual, description);
    }
}
