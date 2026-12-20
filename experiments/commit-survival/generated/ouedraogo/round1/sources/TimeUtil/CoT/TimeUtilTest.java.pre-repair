package ch.qos.logback.core.util;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeUtilTest {

    // Preserve the original default TimeZone so we can restore it after the tests.
    private static TimeZone originalDefaultTimeZone;

    @BeforeClass
    public static void setUpClass() {
        originalDefaultTimeZone = TimeZone.getDefault();
        // Use UTC for deterministic results independent of the machine running the tests.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterClass
    public static void tearDownClass() {
        TimeZone.setDefault(originalDefaultTimeZone);
    }

    /** -----------------------------------------------------------------------
     *  LIST OF PUBLIC METHODS (extracted from TimeUtil)
     * -----------------------------------------------------------------------
     *  public static long computeStartOfNextSecond(long now)
     *  public static long computeStartOfNextMinute(long now)
     *  public static long computeStartOfNextHour(long now)
     *  public static long computeStartOfNextDay(long now)
     *  public static long computeStartOfNextWeek(long now)
     *  public static long computeStartOfNextMonth(long now)
     *  -----------------------------------------------------------------------*/

    /** -------------------------- BASIC FUNCTIONALITY -------------------------- */

    @Test
    public void testComputeStartOfNextSecond_Basic() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 15, 10, 20, 30);
        cal.set(Calendar.MILLISECOND, 123);
        long now = cal.getTimeInMillis();

        long expected = now - 123 + 1000; // strip ms and add one second
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMinute_Basic() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 15, 10, 20, 30);
        cal.set(Calendar.MILLISECOND, 456);
        long now = cal.getTimeInMillis();

        // Zero out seconds & ms, then add one minute
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MINUTE, 1);
        long expected = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextMinute(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextHour_Basic() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 15, 10, 20, 30);
        cal.set(Calendar.MILLISECOND, 789);
        long now = cal.getTimeInMillis();

        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.HOUR_OF_DAY, 1);
        long expected = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextHour(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextDay_Basic() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 15, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long now = cal.getTimeInMillis();

        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long expected = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextWeek_Basic() {
        // Choose a Wednesday; in UTC the first day of week is Sunday.
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 16, 12, 34, 56); // Wednesday
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        // Align to first day of week (Sunday), zero time, then add one week.
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek()); // Sunday
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.WEEK_OF_YEAR, 1);
        long expected = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMonth_Basic() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.JANUARY, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long now = cal.getTimeInMillis();

        cal.set(Calendar.DATE, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MONTH, 1);
        long expected = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual);
    }

    /** -------------------------- EDGE CASES & EXCEPTIONS -------------------------- */

    @Test
    public void testComputeStartOfNextSecond_AtExactSecondBoundary() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 15, 10, 20, 30);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        // Next second should be now + 1000 ms
        long expected = now + 1000;
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMinute_AtExactMinuteBoundary() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 15, 10, 20, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        cal.add(Calendar.MINUTE, 1);
        long expected = cal.getTimeInMillis();
        long actual = TimeUtil.computeStartOfNextMinute(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextHour_AtExactHourBoundary() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 15, 10, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        cal.add(Calendar.HOUR_OF_DAY, 1);
        long expected = cal.getTimeInMillis();
        long actual = TimeUtil.computeStartOfNextHour(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextDay_AtMidnight() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        cal.add(Calendar.DAY_OF_MONTH, 1);
        long expected = cal.getTimeInMillis();
        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextWeek_AtFirstDayBoundary() {
        // Assume first day of week is Sunday.
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 13, 0, 0, 0); // Sunday
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        cal.add(Calendar.WEEK_OF_YEAR, 1);
        long expected = cal.getTimeInMillis();
        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMonth_AtFirstOfMonthBoundary() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        cal.add(Calendar.MONTH, 1);
        long expected = cal.getTimeInMillis();
        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextDay_NegativeTimestamp() {
        // 1960-01-01 12:34:56.789 UTC (negative epoch)
        Calendar cal = Calendar.getInstance();
        cal.set(1960, Calendar.JANUARY, 1, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        long now = cal.getTimeInMillis();

        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long expected = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMonth_LeapYear_February() {
        // 2020-02-29 23:59:59.999 (leap day)
        Calendar cal = Calendar.getInstance();
        cal.set(2020, Calendar.FEBRUARY, 29, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long now = cal.getTimeInMillis();

        // Expect start of March 1st 2020 00:00:00.000
        cal.set(Calendar.DATE, 1);
        cal.set(Calendar.MONTH, Calendar.MARCH);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long expected = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextSecond_LargeTimestamp_NoException() {
        // Use a large positive value that is still safely representable.
        long now = Long.MAX_VALUE - 1_000_000L; // leave room for calendar arithmetic
        // The method should not throw; we only assert that a value is returned.
        long result = TimeUtil.computeStartOfNextSecond(now);
        // No specific expected value – just ensure result is greater than input.
        assertTrue("Result should be greater than the input timestamp", result > now);
    }

    @Test
    public void testComputeStartOfNextMonth_EndOfYear() {
        // 2021-12-31 15:45:30.123
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.DECEMBER, 31, 15, 45, 30);
        cal.set(Calendar.MILLISECOND, 123);
        long now = cal.getTimeInMillis();

        // Expect 2022-01-01 00:00:00.000
        cal.set(Calendar.YEAR, 2022);
        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.DATE, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long expected = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual);
    }
}
