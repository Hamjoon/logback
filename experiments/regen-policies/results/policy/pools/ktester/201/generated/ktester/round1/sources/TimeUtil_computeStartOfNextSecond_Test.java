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
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class TimeUtil_computeStartOfNextSecond_Test {

    /**
     * Helper that converts a GMT‑based epoch millisecond value to the
     * equivalent value in the JVM's default time‑zone.
     *
     * @param gmtLong epoch milliseconds expressed in GMT
     * @return epoch milliseconds expressed in the default time‑zone
     */
    private long correctBasedOnTimeZone(long gmtLong) {
        // The raw epoch millisecond value is absolute; however the original
        // Logback test suite performed this conversion to keep the
        // assertions stable when the default time‑zone is not GMT.
        int offset = TimeZone.getDefault().getRawOffset();
        return gmtLong - offset;
    }

    private static Stream<Arguments> normalCases() {
        return Stream.of(arguments(1672531200123L, 1672531201000L, "Typical timestamp with milliseconds (2023‑01‑01T00:00:00.123Z)"), arguments(1672531200000L, 1672531201000L, "Exact second boundary (2023‑01‑01T00:00:00.000Z)"), arguments(1672531200999L, 1672531201000L, "1 ms before the next second (2023‑01‑01T00:00:00.999Z)"));
    }

    private static Stream<Arguments> negativeCases() {
        return Stream.of(arguments(-1L, 0L, "1 ms before the Unix epoch (1969‑12‑31T23:59:59.999Z)"), arguments(-1001L, -1000L, "Just under two seconds before the epoch (1969‑12‑31T23:59:58.999Z)"));
    }

    private static Stream<Arguments> overflowCases() {
        return Stream.of(// 9223372036854775000 = Long.MAX_VALUE - 500
        arguments(9223372036854775000L, -9223372036854775808L, "Close to Long.MAX_VALUE, adding 1 000 ms overflows to Long.MIN_VALUE"), arguments(9223372036854775807L, -9223372036854775808L, "Exact Long.MAX_VALUE, overflow after adding 1 000 ms"));
    }

    private static Stream<Arguments> zeroAndMinimalCases() {
        return Stream.of(arguments(0L, 1000L, "Epoch start (0 ms) – next second is 1 000 ms"), arguments(999L, 1000L, "Just before the first second (0.999 s) – rounds up to 1 000 ms"));
    }

    /**
     * Verify that a typical timestamp is rounded up to the start of the
     * next second, with milliseconds cleared.
     */
    @Test
    void testTypicalTimestamp() {
        // Given – a known moment in GMT (Mon Nov 20 18:05:17,522 2006)
        long nowGmt = 1164042317522L;
        // Mon Nov 20 18:05:18,000 2006
        long expectedGmt = 1164042318000L;
        // Adjust for the JVM's default time‑zone so the test works everywhere.
        long now = correctBasedOnTimeZone(nowGmt);
        long expected = correctBasedOnTimeZone(expectedGmt);
        // When
        long computed = TimeUtil.computeStartOfNextSecond(now);
        // Then
        assertEquals(expected - now, 478, "The difference between expected and now should be 478 ms");
        assertEquals(expected, computed, "The computed start of the next second must match the expected value");
    }

    /**
     * Verify that a timestamp that already lies exactly on a second boundary
     * is advanced to the following second.
     */
    @Test
    void testExactSecondBoundary() {
        // Given – 2023‑01‑01 12:00:00.000 in GMT
        // exact second
        long nowGmt = 1672574400000L;
        // next second
        long expectedGmt = nowGmt + 1000;
        long now = correctBasedOnTimeZone(nowGmt);
        long expected = correctBasedOnTimeZone(expectedGmt);
        // When
        long computed = TimeUtil.computeStartOfNextSecond(now);
        // Then
        assertEquals(1000, expected - now, "When the input is exactly on a second boundary, the delta must be 1000 ms");
        assertEquals(expected, computed, "The method must return the start of the following second");
    }

    /**
     * Normal (positive) timestamps.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalCases")
    void testNormalCases(long nowGmt, long expectedGmt, String description) {
        long now = correctBasedOnTimeZone(nowGmt);
        long expected = correctBasedOnTimeZone(expectedGmt);
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual, description);
    }

    /**
     * Negative timestamps (pre‑1970).
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("negativeCases")
    void testNegativeTimestamps(long nowGmt, long expectedGmt, String description) {
        long now = correctBasedOnTimeZone(nowGmt);
        long expected = correctBasedOnTimeZone(expectedGmt);
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual, description);
    }

    /**
     * Boundary conditions around {@code Long.MAX_VALUE}.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("overflowCases")
    void testOverflowCases(long nowGmt, long expectedGmt, String description) {
        long now = correctBasedOnTimeZone(nowGmt);
        long expected = correctBasedOnTimeZone(expectedGmt);
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual, description);
    }

    /**
     * Zero and minimal values.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("zeroAndMinimalCases")
    void testZeroAndMinimalValues(long nowGmt, long expectedGmt, String description) {
        long now = correctBasedOnTimeZone(nowGmt);
        long expected = correctBasedOnTimeZone(expectedGmt);
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual, description);
    }
}
