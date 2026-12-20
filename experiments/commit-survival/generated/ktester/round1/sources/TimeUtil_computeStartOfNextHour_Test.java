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
class TimeUtil_computeStartOfNextHour_Test {

    /**
     * Helper that converts a GMT‑based epoch millisecond value to the equivalent
     * value in the JVM's default time‑zone.
     *
     * @param gmtLong epoch milliseconds expressed in GMT
     * @return epoch milliseconds expressed in the default time‑zone
     */
    private long correctBasedOnTimeZone(long gmtLong) {
        int offset = TimeZone.getDefault().getRawOffset();
        return gmtLong - offset;
    }

    private static Stream<Arguments> typicalCases() {
        return Stream.of(arguments("Standard timestamp within a day (2023-03-10 10:15:30.123 UTC). " + "Should round up to 2023-03-10 11:00:00.000 UTC.", 5_998_530_123L, 6_001_200_000L), arguments("Timestamp exactly on an hour boundary (2023-03-10 12:00:00.000 UTC). " + "Next hour start is 13:00:00.000 UTC.", 6_004_800_000L, 6_008_400_000L));
    }

    private static Stream<Arguments> epochBoundaryCases() {
        return Stream.of(arguments("Epoch start (1970-01-01 00:00:00.000 UTC). Next hour start is 01:00:00.000 UTC.", 0L, 3_600_000L), arguments("One millisecond before the epoch (1969-12-31 23:59:59.999 UTC). " + "Method should roll over to the epoch start (00:00:00.000 UTC).", -1L, 0L));
    }

    private static Stream<Arguments> dstTransitionCases() {
        return Stream.of(arguments("Spring forward: 2023-03-12 01:30 EST (06:30 UTC). " + "Next wall‑clock hour is 03:00 EDT (07:00 UTC).", 6_157_800_000L, 6_159_600_000L), arguments("Fall back: 2023-11-05 01:30 EDT (05:30 UTC). " + "After the ambiguous hour the next hour is 02:30 EST (07:30 UTC).", 26_669_400_000L, 26_676_600_000L));
    }

    private static Stream<Arguments> invalidExtremeCases() {
        return Stream.of(arguments("Timestamp close to Long.MAX_VALUE – Calendar cannot represent such a date.", Long.MAX_VALUE), arguments("Timestamp equal to Long.MIN_VALUE – Calendar cannot represent such a date.", Long.MIN_VALUE));
    }

    /**
     * Executes {@link TimeUtil#computeStartOfNextHour(long)} while temporarily
     * setting the JVM default {@link TimeZone} to {@code tz}. The original
     * default zone is restored afterwards.
     *
     * @param now the epoch millisecond to pass to the method
     * @param tz  the time‑zone under which the computation should run
     * @return the computed start‑of‑next‑hour epoch millisecond
     */
    private long computeWithZone(long now, TimeZone tz) {
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(tz);
            return TimeUtil.computeStartOfNextHour(now);
        } finally {
            TimeZone.setDefault(original);
        }
    }

    /**
     * Verifies that {@code computeStartOfNextHour} returns the exact start of the
     * next hour for a given epoch millisecond value, taking the default time‑zone
     * into account (the original test data are expressed in GMT).
     */
    @Test
    void testComputeStartOfNextHour() {
        // GMT reference instant: Mon Nov 20 18:05:17.522 2006
        long nowGmt = 1164045917522L;
        // Expected start of the next hour in GMT: Mon Nov 20 19:00:00.000 2006
        long expectedGmt = 1164049200000L;
        // Adjust both timestamps to the JVM's default time‑zone so the test works
        // regardless of where it runs.
        long now = correctBasedOnTimeZone(nowGmt);
        long expected = correctBasedOnTimeZone(expectedGmt);
        long computed = TimeUtil.computeStartOfNextHour(now);
        // The difference between the expected and the original 'now' should be
        // exactly the number of milliseconds remaining in the current hour.
        assertEquals(expected - now, 1000L * (42 + 60 * 54) + 478, "Difference between expected and now does not match the pre‑computed value");
        // The method must return the exact expected epoch millisecond.
        assertEquals(expected, computed, "Computed start of next hour is incorrect");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("typicalCases")
    void testTypicalCases(String description, long now, long expected) {
        long actual = computeWithZone(now, TimeZone.getTimeZone("UTC"));
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("epochBoundaryCases")
    void testEpochBoundaryCases(String description, long now, long expected) {
        long actual = computeWithZone(now, TimeZone.getTimeZone("UTC"));
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dstTransitionCases")
    void testDstTransitionCases(String description, long now, long expected) {
        long actual = computeWithZone(now, TimeZone.getTimeZone("America/New_York"));
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidExtremeCases")
    void testInvalidExtremeCases(String description, long now) {
        // Use UTC to avoid extra timezone complications.
        assertThrows(IllegalArgumentException.class, () -> computeWithZone(now, TimeZone.getTimeZone("UTC")), description);
    }

    // -----------------------------------------------------------------
    @Test
    void testYearBoundaryCase() {
        // 2023-12-31 23:59:59.999 UTC
        long now = 1_704_067_199_999L;
        // 2024-01-01 00:00:00.000 UTC
        long expected = 1_704_067_200_000L;
        long actual = computeWithZone(now, TimeZone.getTimeZone("UTC"));
        assertEquals(expected, actual, "Year boundary: should round up to midnight of the new year.");
    }

    // -----------------------------------------------------------------
    @Test
    void testLeapYearCase() {
        // 2020-02-28 23:45:00.000 UTC
        long now = 1_583_019_900_000L;
        // 2020-02-29 00:00:00.000 UTC
        long expected = 1_583_020_800_000L;
        long actual = computeWithZone(now, TimeZone.getTimeZone("UTC"));
        assertEquals(expected, actual, "Leap year: should roll over to Feb 29 at midnight.");
    }

    // -----------------------------------------------------------------
    @Test
    void testNegativeTimestampCase() {
        // 1969-12-31 23:59:59.000 UTC
        long now = -1_000L;
        // 1970-01-01 00:00:00.000 UTC
        long expected = 0L;
        long actual = computeWithZone(now, TimeZone.getTimeZone("UTC"));
        assertEquals(expected, actual, "Negative timestamp: should roll over to epoch start.");
    }

    // -----------------------------------------------------------------
    @Test
    void testFarFutureCase() {
        // 2100-01-01 00:00:00.000 UTC
        long now = 4_102_444_800_000L;
        // 2100-01-01 01:00:00.000 UTC
        long expected = 4_102_448_400_000L;
        long actual = computeWithZone(now, TimeZone.getTimeZone("UTC"));
        assertEquals(expected, actual, "Far future: should correctly compute next hour without overflow.");
    }

    // -----------------------------------------------------------------
    @Test
    void testMillisecondEdgeCase() {
        // 2023-03-10 11:00:00.001 UTC
        long now = 1_678_446_000_001L;
        // 2023-03-10 12:00:00.000 UTC
        long expected = 1_678_452_000_000L;
        long actual = computeWithZone(now, TimeZone.getTimeZone("UTC"));
        assertEquals(expected, actual, "Millisecond edge: non‑zero millisecond should be ignored.");
    }
}
