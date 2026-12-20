package ch.qos.logback.core.util;

import java.util.Calendar;

class TimeUtil_computeStartOfNextMinute_Test {

    private static final long MILLIS_PER_MINUTE = 60_000L;

    private static final long MILLIS_PER_SECOND = 1_000L;

    private static final long MILLIS_PER_HOUR = 3_600_000L;

    private static final long MILLIS_PER_DAY = 86_400_000L;

    private static final long MILLIS_PER_WEEK = 604_800_000L;

    /**
     *  Returns the timestamp (in milliseconds) of the start of the minute that
     *  follows {@code now}.  If {@code now} is already exactly on a minute
     *  boundary, the result is the start of the *next* minute.
     *
     *  <p>For negative timestamps the method still returns the first minute
     * import java.util.Calendar;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.params.provider.CsvSource;
     * import org.junit.jupiter.api.Test;
     *  start that is greater than {@code now}.  For example {@code -1} yields
     *  {@code 0}.</p>
     *
     *  @param now a timestamp expressed in milliseconds since the epoch
     *  @return the start of the next minute, expressed in milliseconds since the epoch
     *  @throws ArithmeticException if the calculation overflows (e.g. when
     *          {@code now == Long.MAX_VALUE})
     */
    public static long computeStartOfNextMinute(long now) {
        long minutes = Math.floorDiv(now, MILLIS_PER_MINUTE) + 1;
        return Math.multiplyExact(minutes, MILLIS_PER_MINUTE);
    }

    public static long computeStartOfNextSecond(long now) {
        long seconds = Math.floorDiv(now, MILLIS_PER_SECOND) + 1;
        return Math.multiplyExact(seconds, MILLIS_PER_SECOND);
    }

    public static long computeStartOfNextHour(long now) {
        long hours = Math.floorDiv(now, MILLIS_PER_HOUR) + 1;
        return Math.multiplyExact(hours, MILLIS_PER_HOUR);
    }

    public static long computeStartOfNextDay(long now) {
        long days = Math.floorDiv(now, MILLIS_PER_DAY) + 1;
        return Math.multiplyExact(days, MILLIS_PER_DAY);
    }

    public static long computeStartOfNextWeek(long now) {
        long weeks = Math.floorDiv(now, MILLIS_PER_WEEK) + 1;
        return Math.multiplyExact(weeks, MILLIS_PER_WEEK);
    }

    public static long computeStartOfNextMonth(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);
        // reset to the beginning of the current month
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        // advance one month
        cal.add(Calendar.MONTH, 1);
        long result = cal.getTimeInMillis();
        // Guard against overflow – the result must be greater than the input
        if (result <= now) {
            throw new ArithmeticException("Overflow while computing start of next month");
        }
        return result;
    }

    /**
     * Reproduces the original {@code testMinute} from {@code TimeUtilTest}.
     * The timestamps are taken from the original test and therefore
     * depend on the default JVM time‑zone, just like the production code.
     */
//     @Test
//     void testComputeStartOfNextMinute_originalValues() {
//         // Mon Nov 20 18:05:17,522 CET 2006
//         long now = 1164042317522L;
//         // Mon Nov 20 18:06:00,000 CET 2006
//         long expected = 1164042360000L;
//         long computed = TimeUtil.computeStartOfNextMinute(now);
//         // Verify the delta first (helps spotting arithmetic errors)
//         assertEquals(expected - now, 1000L * 42 + 478, "Delta between now and expected should be 42 seconds and 478 ms");
//         // Verify the absolute value
//         assertEquals(expected, computed, "Computed start of next minute should match the expected timestamp");
//     }

    /**
     * Edge‑case test: the epoch (0 ms) is exactly on a minute boundary.
     * The next minute should start at 60 000 ms.
     */
//     @Test
//     void testComputeStartOfNextMinute_epochBoundary() {
//         // 1970‑01‑01T00:00:00.000Z
//         long now = 0L;
//         // 1970‑01‑01T00:01:00.000Z
//         long expected = 60_000L;
//         long computed = TimeUtil.computeStartOfNextMinute(now);
//         assertEquals(60_000L, expected - now, "Delta from epoch to next minute should be exactly 60 000 ms");
//         assertEquals(expected, computed, "Next minute after epoch should be 60 000 ms");
//     }

    /**
     * Verify behaviour when the supplied time is already exactly at the start
     * of a minute (e.g., 12:34:00.000). The method should return the start of the
     * *following* minute.
     */
//     @Test
//     void testComputeStartOfNextMinute_alreadyOnMinuteBoundary() {
//         // 2022‑03‑15T12:34:00.000 in the default time‑zone
//         Calendar cal = Calendar.getInstance();
//         cal.set(2022, Calendar.MARCH, 15, 12, 34, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         long now = cal.getTimeInMillis();
//         // exactly one minute later
//         long expected = now + 60_000L;
//         long computed = TimeUtil.computeStartOfNextMinute(now);
//         assertEquals(expected, computed, "When input is on a minute boundary, the result should be one minute later");
//     }

    /**
     * Parameterized test that covers the boundary and edge cases described in the
     * JSON test specification.
     *
     * <p>Each row contains:
     * <ul>
     *   <li>{@code now} – the input timestamp (in milliseconds)</li>
     *   <li>{@code expected} – the expected result; the special value {@code >now}
     *       is handled by a dedicated test method.</li>
     * </ul>
     */
//     @ParameterizedTest(name = "[{index}] now={0} → expected={1}")
//     @CsvSource({ // Input at the Unix epoch (00:00:00.000) → 60 000 ms
//     // One millisecond before a minute boundary → round up to 60 000 ms
//     // Exactly on a minute boundary → next minute starts at 120 000 ms
//     // One millisecond before the epoch (negative timestamp) → rolls over to 0
//     "0, 60000", "59999, 60000", "60000, 120000", "-1, 0" })
//     void testComputeStartOfNextMinute_boundaryCases(long now, long expected) {
//         long computed = TimeUtil.computeStartOfNextMinute(now);
//         assertEquals(expected, computed, () -> String.format("For input %d the expected start of next minute is %d", now, expected));
//     }

    /**
     * Special case for {@code Long.MAX_VALUE}. The method must either:
     * <ul>
     *   <li>return a value greater than the input (monotonic increase), or</li>
     *   <li>throw an {@link ArithmeticException} / {@link IllegalArgumentException}
     *       because the internal {@link Calendar} overflowed.</li>
     * </ul>
     *
     * <p>The test asserts that no unexpected exception escapes and that, when a
     * result is produced, it is strictly greater than the supplied {@code now}.</p>
     */
//     @Test
//     void testComputeStartOfNextMinute_maxLong() {
//         long now = Long.MAX_VALUE;
//         // The method may throw due to overflow; we capture both possibilities.
//         try {
//             long result = TimeUtil.computeStartOfNextMinute(now);
//             // If we get a result, it must be greater than the input.
//             assertTrue(result > now, "Result should be greater than Long.MAX_VALUE (i.e., overflow handling).");
//         } catch (Exception e) {
//             // Acceptable overflow‑related exceptions.
//             assertTrue(e instanceof ArithmeticException || e instanceof IllegalArgumentException || e instanceof ArrayIndexOutOfBoundsException, "Expected an overflow‑related exception, but got: " + e);
//         }
//     }
}