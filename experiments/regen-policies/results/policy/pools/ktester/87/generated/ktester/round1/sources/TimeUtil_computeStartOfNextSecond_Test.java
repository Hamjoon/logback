package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Calendar;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimeUtil_computeStartOfNextSecond_Test {

    /**
     * Supplies the test data extracted from the JSON document.
     *
     * @return a stream of arguments (now, expected, description)
     */
    private static Stream<Arguments> provideComputeStartOfNextSecondCases() {
        return Stream.of(// Typical timestamp with milliseconds (2021‑01‑01T00:00:00.123Z)
        Arguments.of(1_609_459_200_123L, 1_609_459_201_000L, "Typical timestamp with milliseconds – should truncate and advance to next second"), // Timestamp already aligned to a second boundary (2021‑01‑01T00:00:00.000Z)
        Arguments.of(1_609_459_200_000L, 1_609_459_201_000L, "Exact second boundary – next second start is exactly one second later"), // Timestamp at the last millisecond of a second (2021‑01‑01T00:00:00.999Z)
        Arguments.of(1_609_459_200_999L, 1_609_459_201_000L, "Last millisecond of a second – should roll over to following second"), // Negative timestamp representing 1969‑12‑31T23:59:59.000Z
        Arguments.of(-1_000L, 0L, "One second before epoch – next second start should be epoch (0 ms)"), // Epoch start (0 ms)
        Arguments.of(0L, 1_000L, "Epoch start – advance to start of next second (1000 ms)"), // Typical mid‑range timestamp with milliseconds
        Arguments.of(123_456_789L, 123_457_000L, "Mid‑range timestamp – truncate to 123456000 ms then add one second"), // Timestamp just before the first whole second
        Arguments.of(999L, 1_000L, "Just before first whole second – truncation drops 999 ms, then add one second"), // Timestamp exactly on a second boundary
        Arguments.of(1_000L, 2_000L, "Exact second boundary – move to next second start (2000 ms)"), // One millisecond before the epoch
        Arguments.of(-1L, 0L, "One millisecond before epoch – after zeroing becomes -1000 ms, then add one second yields 0 ms"), // Very close to Long.MAX_VALUE where adding one second overflows
        Arguments.of(9_223_372_036_854_775_307L, 192L, "Near Long.MAX_VALUE – overflow wraps around to 192 ms"), // Close to Long.MIN_VALUE, stays within range after operation
        Arguments.of(-9_223_372_036_854_775_308L, -9_223_372_036_854_774_000L, "Near Long.MIN_VALUE – truncation and addition stay within long range"));
    }

    @Test
    void testComputeStartOfNextSecond_givenTypicalTimestamp_returnsStartOfNextSecond() {
        // Mon Nov 20 18:05:17,522 CET 2006 (epoch millis)
        long now = 1_164_042_317_522L;
        // Mon Nov 20 18:05:18,000 CET 2006 (epoch millis)
        long expected = 1_164_042_318_000L;
        long computed = TimeUtil.computeStartOfNextSecond(now);
        // Verify the delta is as expected (478 ms) and the absolute value matches
        assertEquals(expected - now, 478L);
        assertEquals(expected, computed);
    }

    @Test
    void testComputeStartOfNextSecond_givenExactEndOfSecond_returnsNextSecondStart() {
        // 5 seconds + 999 ms after epoch
        // 5999 ms
        long now = 5_000L + 999L;
        // 6 seconds exactly after epoch
        long expected = 6_000L;
        long computed = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected - now, 1L);
        assertEquals(expected, computed);
    }

    /**
     * Parameterised test that iterates over all JSON‑defined cases.
     *
     * @param now         input timestamp (milliseconds since epoch)
     * @param expected    the expected start‑of‑next‑second timestamp
     * @param description textual description of the scenario (used as assertion message)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideComputeStartOfNextSecondCases")
    void testComputeStartOfNextSecond_variousInputs(long now, long expected, String description) {
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual, description);
    }
}
