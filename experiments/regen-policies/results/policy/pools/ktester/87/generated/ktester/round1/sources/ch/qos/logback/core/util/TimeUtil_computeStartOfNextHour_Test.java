package ch.qos.logback.core.util;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class TimeUtil_computeStartOfNextHour_Test {

    /**
     * Adjusts a GMT‑based timestamp to the JVM's default time‑zone.
     *
     * @param gmtLong a millisecond value expressed as GMT
     * @return the same instant expressed in the default time‑zone
     */
    private long correctBasedOnTimeZone(long gmtLong) {
        int offset = TimeZone.getDefault().getRawOffset();
        return gmtLong - offset;
    }

    private static Stream<Arguments> typicalCasesProvider() {
        return Stream.of(// 2023‑03‑15T10:15:30.123Z → 2023‑03‑15T11:00:00.000Z
        Arguments.of(1678875330123L, 1678878000000L, "Timestamp 2023‑03‑15T10:15:30.123Z – round up to next hour."), // 2023‑03‑15T10:00:00.000Z → 2023‑03‑15T11:00:00.000Z
        Arguments.of(1678874400000L, 1678878000000L, "Exact hour boundary – move to the following hour."));
    }

    private static Stream<Arguments> boundaryCasesProvider() {
        return Stream.of(// 2023‑03‑15T10:59:59.999Z → 2023‑03‑15T11:00:00.000Z
        Arguments.of(1678877999999L, 1678878000000L, "One millisecond before an hour boundary."), // 2023‑03‑15T11:00:00.001Z → 2023‑03‑15T12:00:00.000Z
        Arguments.of(1678878000001L, 1678881600000L, "One millisecond after an hour boundary."), // 2023‑03‑15T23:30:45.678Z → 2023‑03‑16T00:00:00.000Z (next day)
        Arguments.of(1678923045678L, 1678924800000L, "Timestamp near end of day – rolls over to next day."));
    }

    /**
     * Verifies that {@code computeStartOfNextHour} returns the exact start of the
     * following hour, taking the default JVM time‑zone into account.
     */
    @Test
    void testComputeStartOfNextHour() {
        // Mon Nov 20 18:05:17,522 GMT 2006 (the same instant used in the original test)
        long now = 1164045917522L;
        now = correctBasedOnTimeZone(now);
        // Expected: Mon Nov 20 19:00:00 GMT 2006
        long expected = 1164049200000L;
        expected = correctBasedOnTimeZone(expected);
        long computed = TimeUtil.computeStartOfNextHour(now);
        // Difference in milliseconds between the expected start of the next hour
        // and the supplied timestamp.
        long expectedDelta = expected - now;
        long actualDelta = computed - now;
        Assertions.assertEquals(expectedDelta, actualDelta, "Delta between now and the start of the next hour should match.");
        Assertions.assertEquals(expected, computed, "computeStartOfNextHour should return the exact start of the next hour.");
    }

    /**
     * Edge case: when the supplied instant is exactly on the hour boundary,
     * the method should return the start of the *next* hour (i.e., one hour later).
     */
    @Test
    void testExactHourBoundary() {
        // 2022‑03‑15 10:00:00.000 in the default time‑zone
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 15, 10, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();
        // one hour later
        long expected = now + 3_600_000L;
        long computed = TimeUtil.computeStartOfNextHour(now);
        Assertions.assertEquals(expected, computed, "When the input is exactly on the hour, the next hour start should be one hour later.");
    }

    /**
     * Typical timestamps:
     * <ul>
     *   <li>A random moment inside an hour – should round up to the next hour.</li>
     *   <li>An exact hour boundary – should advance one full hour.</li>
     * </ul>
     */
    @ParameterizedTest(name = "[Typical] {index}: now={0} → expected={1} – {2}")
    @MethodSource("typicalCasesProvider")
    void testTypicalCases(long nowUtc, long expectedUtc, String description) {
        long now = correctBasedOnTimeZone(nowUtc);
        long expected = correctBasedOnTimeZone(expectedUtc);
        long actual = TimeUtil.computeStartOfNextHour(now);
        Assertions.assertEquals(expected, actual, () -> "Failed typical case: " + description);
    }

    /**
     * Edge‑case timestamps that sit right before or after an hour boundary,
     * as well as a case that rolls over to the next day.
     */
    @ParameterizedTest(name = "[Boundary] {index}: now={0} → expected={1} – {2}")
    @MethodSource("boundaryCasesProvider")
    void testBoundaryCases(long nowUtc, long expectedUtc, String description) {
        long now = correctBasedOnTimeZone(nowUtc);
        long expected = correctBasedOnTimeZone(expectedUtc);
        long actual = TimeUtil.computeStartOfNextHour(now);
        Assertions.assertEquals(expected, actual, () -> "Failed boundary case: " + description);
    }
}
