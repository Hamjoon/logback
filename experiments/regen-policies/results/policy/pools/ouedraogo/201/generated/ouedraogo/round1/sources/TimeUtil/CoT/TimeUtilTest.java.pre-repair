package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;

/**
 * Unit tests for {@link TimeUtil}.
 *
 * The tests cover:
 * 1. Basic functionality of each public method.
 * 2. Edge‑cases such as timestamps exactly on a boundary,
 *    negative timestamps (pre‑1970), and month‑length variations.
 * 3. Verification that the returned value is the start of the
 *    expected next time unit (millisecond component is zero).
 */
public class TimeUtilTest {

    /* --------------------------------------------------------------------- */
    /* 1. List of public methods (extracted from TimeUtil)                    */
    /* --------------------------------------------------------------------- */
    // public static long computeStartOfNextSecond(long now)
    // public static long computeStartOfNextMinute(long now)
    // public static long computeStartOfNextHour(long now)
    // public static long computeStartOfNextDay(long now)
    // public static long computeStartOfNextWeek(long now)
    // public static long computeStartOfNextMonth(long now)

    /* --------------------------------------------------------------------- */
    /* Helper to build a Date from explicit fields (year, month, etc.)      */
    /* --------------------------------------------------------------------- */
    private long buildTime(int year, int month, int day,
                           int hour, int minute, int second, int millis) {
        Calendar cal = Calendar.getInstance();
        cal.clear(); // start from a clean slate
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal.getTimeInMillis();
    }

    /* --------------------------------------------------------------------- */
    /* 2. Basic functionality tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testComputeStartOfNextSecond_Basic() {
        long now = buildTime(2021, Calendar.MARCH, 14, 12, 34, 56, 789);
        long expected = buildTime(2021, Calendar.MARCH, 14, 12, 34, 57, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    @Test
    public void testComputeStartOfNextMinute_Basic() {
        long now = buildTime(2021, Calendar.MARCH, 14, 12, 34, 45, 123);
        long expected = buildTime(2021, Calendar.MARCH, 14, 12, 35, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));
    }

    @Test
    public void testComputeStartOfNextHour_Basic() {
        long now = buildTime(2021, Calendar.MARCH, 14, 12, 15, 30, 999);
        long expected = buildTime(2021, Calendar.MARCH, 14, 13, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextHour(now));
    }

    @Test
    public void testComputeStartOfNextDay_Basic() {
        long now = buildTime(2021, Calendar.MARCH, 14, 23, 59, 59, 999);
        long expected = buildTime(2021, Calendar.MARCH, 15, 0, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now));
    }

    @Test
    public void testComputeStartOfNextWeek_Basic() {
        // Choose a known date (Wednesday) and compute the next week start.
        long now = buildTime(2021, Calendar.MARCH, 10, 10, 20, 30, 400); // 2021-03-10 is Wednesday
        Calendar expectedCal = Calendar.getInstance();
        expectedCal.setTimeInMillis(now);
        int firstDay = expectedCal.getFirstDayOfWeek(); // locale dependent (usually Sunday or Monday)
        expectedCal.set(Calendar.DAY_OF_WEEK, firstDay);
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expectedCal.add(Calendar.WEEK_OF_YEAR, 1);
        long expected = expectedCal.getTimeInMillis();

        assertEquals(expected, TimeUtil.computeStartOfNextWeek(now));
    }

    @Test
    public void testComputeStartOfNextMonth_Basic() {
        long now = buildTime(2021, Calendar.JANUARY, 31, 15, 45, 30, 123);
        long expected = buildTime(2021, Calendar.FEBRUARY, 1, 0, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    /* --------------------------------------------------------------------- */
    /* 3. Edge‑case tests                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testComputeStartOfNextSecond_ExactBoundary() {
        long now = buildTime(2021, Calendar.MARCH, 14, 12, 34, 56, 0);
        long expected = buildTime(2021, Calendar.MARCH, 14, 12, 34, 57, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    @Test
    public void testComputeStartOfNextSecond_NegativeTimestamp() {
        // -1 ms => 1969-12-31 23:59:59.999
        long now = -1L;
        long expected = 0L; // 1970-01-01 00:00:00.000
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    @Test
    public void testComputeStartOfNextMinute_ExactBoundary() {
        long now = buildTime(2021, Calendar.MARCH, 14, 12, 34, 0, 0);
        long expected = buildTime(2021, Calendar.MARCH, 14, 12, 35, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));
    }

    @Test
    public void testComputeStartOfNextHour_ExactBoundary() {
        long now = buildTime(2021, Calendar.MARCH, 14, 12, 0, 0, 0);
        long expected = buildTime(2021, Calendar.MARCH, 14, 13, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextHour(now));
    }

    @Test
    public void testComputeStartOfNextDay_ExactBoundary() {
        long now = buildTime(2021, Calendar.MARCH, 14, 0, 0, 0, 0);
        long expected = buildTime(2021, Calendar.MARCH, 15, 0, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now));
    }

    @Test
    public void testComputeStartOfNextWeek_OnFirstDayAtMidnight() {
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2021, Calendar.MARCH, 7, 0, 0, 0); // Assume 7 March 2021 is the first day of week in the default locale
        int firstDay = cal.getFirstDayOfWeek();
        // Force the date to be exactly the first day of week at 00:00:00.000
        cal.set(Calendar.DAY_OF_WEEK, firstDay);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        // Expected = same day + 1 week
        cal.add(Calendar.WEEK_OF_YEAR, 1);
        long expected = cal.getTimeInMillis();

        assertEquals(expected, TimeUtil.computeStartOfNextWeek(now));
    }

    @Test
    public void testComputeStartOfNextMonth_EndOfYear() {
        long now = buildTime(2020, Calendar.DECEMBER, 31, 23, 59, 59, 999);
        long expected = buildTime(2021, Calendar.JANUARY, 1, 0, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    @Test
    public void testComputeStartOfNextMonth_FebruaryNonLeapYear() {
        // 2021 is not a leap year; 28 Feb -> 1 Mar
        long now = buildTime(2021, Calendar.FEBRUARY, 28, 10, 20, 30, 400);
        long expected = buildTime(2021, Calendar.MARCH, 1, 0, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    @Test
    public void testComputeStartOfNextMonth_FebruaryLeapYear() {
        // 2020 is a leap year; 29 Feb -> 1 Mar
        long now = buildTime(2020, Calendar.FEBRUARY, 29, 12, 0, 0, 0);
        long expected = buildTime(2020, Calendar.MARCH, 1, 0, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    /* --------------------------------------------------------------------- */
    /* 4. Overflow scenario – ensure method does not throw (behaviour is    */
    /*    defined by Calendar, which wraps around).                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testComputeStartOfNextSecond_Overflow() {
        long now = Long.MAX_VALUE - 500; // Very large value, close to overflow
        // The method should still return a long; we only assert that it does not
        // throw an exception and returns a value greater than 'now'.
        long result = TimeUtil.computeStartOfNextSecond(now);
        assertTrue("Result should be greater than the input even near overflow", result > now);
    }

    @Test
    public void testComputeStartOfNextMonth_Overflow() {
        long now = Long.MAX_VALUE - 1000000L;
        long result = TimeUtil.computeStartOfNextMonth(now);
        assertTrue(result > now);
    }
}
