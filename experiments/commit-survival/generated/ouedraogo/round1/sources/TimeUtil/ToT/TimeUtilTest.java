package ch.qos.logback.core.util;

import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeUtilTest {

    /**
     * Force UTC for all tests so that results are deterministic regardless of the machine's default
     * time‑zone or locale.
     */
    @BeforeClass
    public static void setUpClass() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    /** Helper to build a millisecond epoch from explicit calendar fields (month is 0‑based). */
    private static long ts(int year, int month, int day,
                           int hour, int minute, int second, int millis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setLenient(false);
        cal.clear();
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal.getTimeInMillis();
    }

    /** Expected value for the start of the next second. */
    private static long expectedNextSecond(long now) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(new Date(now));
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.SECOND, 1);
        return cal.getTimeInMillis();
    }

    /** Expected value for the start of the next minute. */
    private static long expectedNextMinute(long now) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(new Date(now));
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.add(Calendar.MINUTE, 1);
        return cal.getTimeInMillis();
    }

    /** Expected value for the start of the next hour. */
    private static long expectedNextHour(long now) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(new Date(now));
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.add(Calendar.HOUR, 1);
        return cal.getTimeInMillis();
    }

    /** Expected value for the start of the next day. */
    private static long expectedNextDay(long now) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(new Date(now));
        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        return cal.getTimeInMillis();
    }

    /** Expected value for the start of the next week. */
    private static long expectedNextWeek(long now) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(new Date(now));

        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.WEEK_OF_YEAR, 1);
        return cal.getTimeInMillis();
    }

    /** Expected value for the start of the next month. */
    private static long expectedNextMonth(long now) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(new Date(now));

        cal.set(Calendar.DATE, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MONTH, 1);
        return cal.getTimeInMillis();
    }

    // -------------------------------------------------------------------------
    //  Tests for computeStartOfNextSecond
    // -------------------------------------------------------------------------

    @Test
    public void testComputeStartOfNextSecond_Typical() {
        long now = ts(2022, Calendar.MAY, 15, 12, 34, 56, 789);
        long expected = expectedNextSecond(now);
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    @Test
    public void testComputeStartOfNextSecond_EdgeAtMillisecondZero() {
        long now = ts(2022, Calendar.JANUARY, 1, 0, 0, 0, 0);
        long expected = expectedNextSecond(now);
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    // -------------------------------------------------------------------------
    //  Tests for computeStartOfNextMinute
    // -------------------------------------------------------------------------

    @Test
    public void testComputeStartOfNextMinute_Typical() {
        long now = ts(2022, Calendar.MAY, 15, 12, 34, 56, 789);
        long expected = expectedNextMinute(now);
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));
    }

    @Test
    public void testComputeStartOfNextMinute_EdgeAtSecondZero() {
        long now = ts(2022, Calendar.FEBRUARY, 28, 23, 59, 0, 0);
        long expected = expectedNextMinute(now);
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));
    }

    // -------------------------------------------------------------------------
    //  Tests for computeStartOfNextHour
    // -------------------------------------------------------------------------

    @Test
    public void testComputeStartOfNextHour_Typical() {
        long now = ts(2022, Calendar.MAY, 15, 12, 34, 56, 789);
        long expected = expectedNextHour(now);
        assertEquals(expected, TimeUtil.computeStartOfNextHour(now));
    }

    @Test
    public void testComputeStartOfNextHour_EdgeAtMinuteAndSecondZero() {
        long now = ts(2022, Calendar.MARCH, 31, 23, 0, 0, 0);
        long expected = expectedNextHour(now);
        assertEquals(expected, TimeUtil.computeStartOfNextHour(now));
    }

    // -------------------------------------------------------------------------
    //  Tests for computeStartOfNextDay
    // -------------------------------------------------------------------------

    @Test
    public void testComputeStartOfNextDay_Typical() {
        long now = ts(2022, Calendar.MAY, 15, 12, 34, 56, 789);
        long expected = expectedNextDay(now);
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now));
    }

    @Test
    public void testComputeStartOfNextDay_EndOfMonth() {
        long now = ts(2022, Calendar.JANUARY, 31, 23, 59, 59, 999);
        long expected = expectedNextDay(now);
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now));
    }

    // -------------------------------------------------------------------------
    //  Tests for computeStartOfNextWeek
    // -------------------------------------------------------------------------

    @Test
    public void testComputeStartOfNextWeek_Typical() {
        // A known Sunday (2022‑05‑15). In UTC locale the first day of week is Monday.
        long now = ts(2022, Calendar.MAY, 15, 10, 20, 30, 400);
        long expected = expectedNextWeek(now);
        assertEquals(expected, TimeUtil.computeStartOfNextWeek(now));
    }

    @Test
    public void testComputeStartOfNextWeek_OnFirstDayOfWeek() {
        // Monday 2022‑05‑16 00:00:00.000 – the next week should be Monday 2022‑05‑23.
        long now = ts(2022, Calendar.MAY, 16, 0, 0, 0, 0);
        long expected = expectedNextWeek(now);
        assertEquals(expected, TimeUtil.computeStartOfNextWeek(now));
    }

    // -------------------------------------------------------------------------
    //  Tests for computeStartOfNextMonth
    // -------------------------------------------------------------------------

    @Test
    public void testComputeStartOfNextMonth_Typical() {
        long now = ts(2022, Calendar.JANUARY, 15, 12, 34, 56, 789);
        long expected = expectedNextMonth(now);
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    @Test
    public void testComputeStartOfNextMonth_EndOfMonth_January() {
        long now = ts(2022, Calendar.JANUARY, 31, 23, 59, 59, 999);
        long expected = expectedNextMonth(now);
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    @Test
    public void testComputeStartOfNextMonth_EndOfYear() {
        long now = ts(2022, Calendar.DECEMBER, 31, 12, 0, 0, 0);
        long expected = expectedNextMonth(now);
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    // -------------------------------------------------------------------------
    //  Edge / error scenarios
    // -------------------------------------------------------------------------

    @Test
    public void testComputeStartOfNextSecond_NegativeTimestamp() {
        long now = -123456789L; // before epoch
        long result = TimeUtil.computeStartOfNextSecond(now);
        assertTrue("Result must be greater than the input timestamp", result > now);
        // Verify that the result aligns on a whole second boundary.
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(result);
        assertEquals(0, cal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testComputeStartOfNextMonth_FebruaryNonLeapYear() {
        // 2021‑02‑28 is the last day of February in a non‑leap year.
        long now = ts(2021, Calendar.FEBRUARY, 28, 15, 45, 30, 123);
        long expected = expectedNextMonth(now);
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    @Test
    public void testComputeStartOfNextMonth_FebruaryLeapYear() {
        // 2020‑02‑29 exists only in a leap year.
        long now = ts(2020, Calendar.FEBRUARY, 29, 23, 59, 59, 999);
        long expected = expectedNextMonth(now);
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }
}
