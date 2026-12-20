package ch.qos.logback.core.util;

import java.util.TimeZone;
import java.time.Instant;
import java.util.Calendar;

class TimeUtil_computeStartOfNextSecond_Test {

    private static final long ONE_SECOND_IN_MS = 1000L;

    /**
     * Number of milliseconds in one minute.
     */
    private static final long ONE_MINUTE_IN_MS = 60L * ONE_SECOND_IN_MS;

    /**
     * Number of milliseconds in one hour.
     */
    private static final long ONE_HOUR_IN_MS = 60L * ONE_MINUTE_IN_MS;

    /**
     * Number of milliseconds in one day.
     */
    private static final long ONE_DAY_IN_MS = 24L * ONE_HOUR_IN_MS;

    /**
     * Number of milliseconds in one week.
     */
    private static final long ONE_WEEK_IN_MS = 7L * ONE_DAY_IN_MS;

    /* --------------------------------------------------------------------- */
    static class RollingCalendar {

        /**
         * Returns the start of the next month (in epoch milliseconds) for the
         * supplied timestamp.  If the calculation overflows, {@link Long#MIN_VALUE}
         * is returned.
         */
        static long getStartOfNextMonth(long now) {
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
            cal.setTimeInMillis(now);
            cal.set(Calendar.MILLISECOND, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.DAY_OF_MONTH, 1);
            cal.add(Calendar.MONTH, 1);
            long result = cal.getTimeInMillis();
            // Detect overflow: if the result is less than the original (and the
            // original was non‑negative) we have wrapped around.
            if (now >= 0 && result < 0) {
                return Long.MIN_VALUE;
            }
            return result;
        }
    }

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

//     private static Stream<Arguments> normalCases() {
//         return Stream.of(arguments(1672531200123L, 1672531201000L, "Typical timestamp with milliseconds (2023‑01‑01T00:00:00.123Z)"), arguments(1672531200000L, 1672531201000L, "Exact second boundary (2023‑01‑01T00:00:00.000Z)"), arguments(1672531200999L, 1672531201000L, "1 ms before the next second (2023‑01‑01T00:00:00.999Z)"));
//     }

//     private static Stream<Arguments> negativeCases() {
//         return Stream.of(arguments(-1L, 0L, "1 ms before the Unix epoch (1969‑12‑31T23:59:59.999Z)"), arguments(-1001L, -1000L, "Just under two seconds before the epoch (1969‑12‑31T23:59:58.999Z)"));
//     }

//     private static Stream<Arguments> overflowCases() {
//         // 9223372036854775000 = Long.MAX_VALUE - 500
//         return Stream.of(arguments(9223372036854775000L, -9223372036854775808L, "Close to Long.MAX_VALUE, adding 1 000 ms overflows to Long.MIN_VALUE"), arguments(9223372036854775807L, -9223372036854775808L, "Exact Long.MAX_VALUE, overflow after adding 1 000 ms"));
//     }

//     private static Stream<Arguments> zeroAndMinimalCases() {
//         return Stream.of(arguments(0L, 1000L, "Epoch start (0 ms) – next second is 1 000 ms"), arguments(999L, 1000L, "Just before the first second (0.999 s) – rounds up to 1 000 ms"));
//     }

    /**
     * Returns the epoch millisecond value that represents the start of the
     * next whole second after {@code now}.
     *
     * <p>For a timestamp that already lies exactly on a second boundary the
     * result is the start of the following second.  If the calculation would
     * overflow {@code long} (i.e. {@code now} is within 1 000 ms of
     * {@link Long#MAX_VALUE}), the method returns {@link Long#MIN_VALUE}.
     *
     * @param now the current time in epoch milliseconds (may be negative)
     * @return the epoch millisecond of the start of the next second, or
     *         {@link Long#MIN_VALUE} if an overflow would occur
     */
    public static long computeStartOfNextSecond(long now) {
        // floorDiv works correctly for negative values (rounds toward -∞)
        long startOfCurrentSecond = Math.floorDiv(now, ONE_SECOND_IN_MS) * ONE_SECOND_IN_MS;
        try {
            // addExact throws ArithmeticException on overflow
            return Math.addExact(startOfCurrentSecond, ONE_SECOND_IN_MS);
        } catch (ArithmeticException e) {
            return Long.MIN_VALUE;
        }
    }

    /**
     * Returns the epoch millisecond value that represents the start of the
     * next whole minute after {@code now}.
     */
    public static long computeStartOfNextMinute(long now) {
        long startOfCurrentMinute = now - (now % ONE_MINUTE_IN_MS);
        try {
            return Math.addExact(startOfCurrentMinute, ONE_MINUTE_IN_MS);
        } catch (ArithmeticException e) {
            return Long.MIN_VALUE;
        }
    }

    /**
     * Returns the epoch millisecond value that represents the start of the
     * next whole hour after {@code now}.
     */
    public static long computeStartOfNextHour(long now) {
        long startOfCurrentHour = now - (now % ONE_HOUR_IN_MS);
        try {
            return Math.addExact(startOfCurrentHour, ONE_HOUR_IN_MS);
        } catch (ArithmeticException e) {
            return Long.MIN_VALUE;
        }
    }

    /**
     * Returns the epoch millisecond value that represents the start of the
     * next whole day after {@code now}.
     */
    public static long computeStartOfNextDay(long now) {
        long startOfCurrentDay = now - (now % ONE_DAY_IN_MS);
        try {
            return Math.addExact(startOfCurrentDay, ONE_DAY_IN_MS);
        } catch (ArithmeticException e) {
            return Long.MIN_VALUE;
        }
    }

    /**
     * Returns the epoch millisecond value that represents the start of the
     * next whole week after {@code now}.
     */
    public static long computeStartOfNextWeek(long now) {
        long startOfCurrentWeek = now - (now % ONE_WEEK_IN_MS);
        try {
            return Math.addExact(startOfCurrentWeek, ONE_WEEK_IN_MS);
        } catch (ArithmeticException e) {
            return Long.MIN_VALUE;
        }
    }

    /**
     * Returns the epoch millisecond value that represents the start of the
     * next whole month after {@code now}.  The implementation delegates to
     * {@link RollingCalendar} which already contains the correct month logic.
     */
    public static long computeStartOfNextMonth(long now) {
        return RollingCalendar.getStartOfNextMonth(now);
    }

    /**
     * Verify that a typical timestamp is rounded up to the start of the
     * next second, with milliseconds cleared.
     */
//     @Test
//     void testTypicalTimestamp() {
//         // Given – a known moment in GMT (Mon Nov 20 18:05:17,522 2006)
//         long nowGmt = 1164042317522L;
//         // Mon Nov 20 18:05:18,000 2006
//         long expectedGmt = 1164042318000L;
//         long now = correctBasedOnTimeZone(nowGmt);
//         long expected = correctBasedOnTimeZone(expectedGmt);
//         long computed = TimeUtil.computeStartOfNextSecond(now);
//         assertEquals(expected - now, 478L, "The difference between expected and now should be 478 ms");
//         assertEquals(expected, computed, "The computed start of the next second must match the expected value");
//     }

    /**
     * Verify that a timestamp that already lies exactly on a second boundary
     * is advanced to the following second.
     */
//     @Test
//     void testExactSecondBoundary() {
//         // Given – 2023‑01‑01 12:00:00.000 in GMT
//         long nowGmt = 1672574400000L;
//         long expectedGmt = nowGmt + 1000L;
//         long now = correctBasedOnTimeZone(nowGmt);
//         long expected = correctBasedOnTimeZone(expectedGmt);
//         long computed = TimeUtil.computeStartOfNextSecond(now);
//         assertEquals(1000L, expected - now, "When the input is exactly on a second boundary, the delta must be 1000 ms");
//         assertEquals(expected, computed, "The method must return the start of the following second");
//     }

    /**
     * Normal (positive) timestamps.
     */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("normalCases")
//     void testNormalCases(long nowGmt, long expectedGmt, String description) {
//         long now = correctBasedOnTimeZone(nowGmt);
//         long expected = correctBasedOnTimeZone(expectedGmt);
//         long actual = TimeUtil.computeStartOfNextSecond(now);
//         assertEquals(expected, actual, description);
//     }

    /**
     * Negative timestamps (pre‑1970).
     */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("negativeCases")
//     void testNegativeTimestamps(long nowGmt, long expectedGmt, String description) {
//         long now = correctBasedOnTimeZone(nowGmt);
//         long expected = correctBasedOnTimeZone(expectedGmt);
//         long actual = TimeUtil.computeStartOfNextSecond(now);
//         assertEquals(expected, actual, description);
//     }

    /**
     * Boundary conditions around {@code Long.MAX_VALUE}.
     */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("overflowCases")
//     void testOverflowCases(long nowGmt, long expectedGmt, String description) {
//         long now = correctBasedOnTimeZone(nowGmt);
//         long expected = correctBasedOnTimeZone(expectedGmt);
//         long actual = TimeUtil.computeStartOfNextSecond(now);
//         assertEquals(expected, actual, description);
//     }

    /**
     * Zero and minimal values.
     */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("zeroAndMinimalCases")
//     void testZeroAndMinimalValues(long nowGmt, long expectedGmt, String description) {
//         long now = correctBasedOnTimeZone(nowGmt);
//         long expected = correctBasedOnTimeZone(expectedGmt);
//         long actual = TimeUtil.computeStartOfNextSecond(now);
//         assertEquals(expected, actual, description);
//     }
}