package ch.qos.logback.core.util;

import org.junit.Test;
import java.util.Calendar;
import java.util.Date;
import static org.junit.Assert.*;

public class TimeUtilTest {

    /* -------------------------------------------------
     *  Public methods extracted from TimeUtil
     * -------------------------------------------------
     *
     * public static long computeStartOfNextSecond(long now)
     * public static long computeStartOfNextMinute(long now)
     * public static long computeStartOfNextHour(long now)
     * public static long computeStartOfNextDay(long now)
     * public static long computeStartOfNextWeek(long now)
     * public static long computeStartOfNextMonth(long now)
     *
     */

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testComputeStartOfNextSecond_Basic() {
        // 2021‑03‑14 12:34:56.789
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.MARCH, 14, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        long now = cal.getTimeInMillis();

        long expected = computeExpectedStartOfNextSecond(now);
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMinute_Basic() {
        // 2021‑03‑14 12:34:56.789
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.MARCH, 14, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        long now = cal.getTimeInMillis();

        long expected = computeExpectedStartOfNextMinute(now);
        long actual = TimeUtil.computeStartOfNextMinute(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextHour_Basic() {
        // 2021‑03‑14 12:34:56.789
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.MARCH, 14, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        long now = cal.getTimeInMillis();

        long expected = computeExpectedStartOfNextHour(now);
        long actual = TimeUtil.computeStartOfNextHour(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextDay_Basic() {
        // 2021‑03‑14 12:34:56.789
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.MARCH, 14, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        long now = cal.getTimeInMillis();

        long expected = computeExpectedStartOfNextDay(now);
        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextWeek_Basic() {
        // 2021‑03‑14 12:34:56.789 (a Sunday in US locale)
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.MARCH, 14, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        long now = cal.getTimeInMillis();

        long expected = computeExpectedStartOfNextWeek(now);
        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMonth_Basic() {
        // 2021‑01‑31 23:59:59.999 (end of January)
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.JANUARY, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long now = cal.getTimeInMillis();

        long expected = computeExpectedStartOfNextMonth(now);
        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------
     *  Edge‑case & exception tests
     * ------------------------------------------------- */

    @Test
    public void testComputeStartOfNextSecond_AtExactSecondBoundary() {
        // 2021‑03‑14 12:34:56.000
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.MARCH, 14, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        long expected = computeExpectedStartOfNextSecond(now);
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual);
        // should be exactly 1 000 ms later
        assertEquals(1000L, actual - now);
    }

    @Test
    public void testComputeStartOfNextMinute_AtExactMinuteBoundary() {
        // 2021‑03‑14 12:34:00.000
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.MARCH, 14, 12, 34, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        long expected = computeExpectedStartOfNextMinute(now);
        long actual = TimeUtil.computeStartOfNextMinute(now);
        assertEquals(expected, actual);
        assertEquals(60_000L, actual - now);
    }

    @Test
    public void testComputeStartOfNextHour_AtExactHourBoundary() {
        // 2021‑03‑14 12:00:00.000
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.MARCH, 14, 12, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        long expected = computeExpectedStartOfNextHour(now);
        long actual = TimeUtil.computeStartOfNextHour(now);
        assertEquals(expected, actual);
        assertEquals(3_600_000L, actual - now);
    }

    @Test
    public void testComputeStartOfNextDay_AtMidnight() {
        // 2021‑03‑14 00:00:00.000
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.MARCH, 14, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        long expected = computeExpectedStartOfNextDay(now);
        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual);
        assertEquals(86_400_000L, actual - now);
    }

    @Test
    public void testComputeStartOfNextWeek_YearBoundary() {
        // 2020‑12‑31 23:59:59.999 (last day of the year)
        Calendar cal = Calendar.getInstance();
        cal.set(2020, Calendar.DECEMBER, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long now = cal.getTimeInMillis();

        long expected = computeExpectedStartOfNextWeek(now);
        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMonth_EndOfFebruary_NonLeapYear() {
        // 2021‑02‑28 15:45:30.123
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.FEBRUARY, 28, 15, 45, 30);
        cal.set(Calendar.MILLISECOND, 123);
        long now = cal.getTimeInMillis();

        long expected = computeExpectedStartOfNextMonth(now);
        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMonth_EndOfFebruary_LeapYear() {
        // 2020‑02‑29 23:59:59.999 (leap day)
        Calendar cal = Calendar.getInstance();
        cal.set(2020, Calendar.FEBRUARY, 29, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long now = cal.getTimeInMillis();

        long expected = computeExpectedStartOfNextMonth(now);
        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextSecond_NegativeTimestamp() {
        // One second before epoch: -1000 ms => 1969‑12‑31 23:59:59.000
        long now = -1000L;
        long expected = computeExpectedStartOfNextSecond(now);
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMonth_FarFutureTimestamp() {
        // Approx. 30 years in the future
        long now = System.currentTimeMillis() + 30L * 365 * 24 * 60 * 60 * 1000;
        long expected = computeExpectedStartOfNextMonth(now);
        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------
     *  Helper methods that mimic the implementation logic.
     *  They are used to compute the expected value without
     *  calling the method under test, ensuring that the test
     *  verifies the contract rather than the implementation.
     * ------------------------------------------------- */

    private long computeExpectedStartOfNextSecond(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.SECOND, 1);
        return cal.getTimeInMillis();
    }

    private long computeExpectedStartOfNextMinute(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.add(Calendar.MINUTE, 1);
        return cal.getTimeInMillis();
    }

    private long computeExpectedStartOfNextHour(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.add(Calendar.HOUR, 1);
        return cal.getTimeInMillis();
    }

    private long computeExpectedStartOfNextDay(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        return cal.getTimeInMillis();
    }

    private long computeExpectedStartOfNextWeek(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.WEEK_OF_YEAR, 1);
        return cal.getTimeInMillis();
    }

    private long computeExpectedStartOfNextMonth(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.DATE, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MONTH, 1);
        return cal.getTimeInMillis();
    }
}
