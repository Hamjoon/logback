package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;

public class TimeUtilTest {

    /* ----------------------------------------------------------------------
     * Helper that creates a Calendar instance with the given fields and returns
     * the corresponding epoch millisecond value.
     * ---------------------------------------------------------------------- */
    private static long epoch(int year, int month /* 0‑based */, int day,
                              int hour, int minute, int second, int milli) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.MONTH, month);
        cal.set(Calendar.DAY_OF_MONTH, day);
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, second);
        cal.set(Calendar.MILLISECOND, milli);
        return cal.getTimeInMillis();
    }

    /* ----------------------------------------------------------------------
     * computeStartOfNextSecond
     * ---------------------------------------------------------------------- */
    @Test
    public void testComputeStartOfNextSecond_MidMillisecond() {
        long now = epoch(2021, Calendar.MARCH, 15, 12, 34, 56, 123);
        long expected = ((now / 1000) + 1) * 1000; // round‑up to next whole second
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    @Test
    public void testComputeStartOfNextSecond_ExactSecondBoundary() {
        long now = epoch(2021, Calendar.MARCH, 15, 12, 34, 56, 0);
        long expected = now + 1000;
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    @Test
    public void testComputeStartOfNextSecond_EndOfSecond() {
        long now = epoch(2021, Calendar.MARCH, 15, 12, 34, 56, 999);
        long expected = ((now / 1000) + 1) * 1000;
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    /* ----------------------------------------------------------------------
     * computeStartOfNextMinute
     * ---------------------------------------------------------------------- */
    @Test
    public void testComputeStartOfNextMinute_MidSecond() {
        long now = epoch(2021, Calendar.APRIL, 10, 8, 15, 30, 456);
        long expected = ((now / (60 * 1000)) + 1) * 60 * 1000;
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));
    }

    @Test
    public void testComputeStartOfNextMinute_ExactMinuteBoundary() {
        long now = epoch(2021, Calendar.APRIL, 10, 8, 15, 0, 0);
        long expected = now + 60 * 1000;
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));
    }

    /* ----------------------------------------------------------------------
     * computeStartOfNextHour
     * ---------------------------------------------------------------------- */
    @Test
    public void testComputeStartOfNextHour_MidMinute() {
        long now = epoch(2021, Calendar.MAY, 5, 14, 22, 33, 777);
        long expected = ((now / (60 * 60 * 1000)) + 1) * 60 * 60 * 1000;
        assertEquals(expected, TimeUtil.computeStartOfNextHour(now));
    }

    @Test
    public void testComputeStartOfNextHour_ExactHourBoundary() {
        long now = epoch(2021, Calendar.MAY, 5, 14, 0, 0, 0);
        long expected = now + 60 * 60 * 1000;
        assertEquals(expected, TimeUtil.computeStartOfNextHour(now));
    }

    /* ----------------------------------------------------------------------
     * computeStartOfNextDay
     * ---------------------------------------------------------------------- */
    @Test
    public void testComputeStartOfNextDay_CrossMidnight() {
        // 2021‑06‑30 23:59:59.999 → 2021‑07‑01 00:00:00.000
        long now = epoch(2021, Calendar.JUNE, 30, 23, 59, 59, 999);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);
        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        long expected = cal.getTimeInMillis();
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now));
    }

    @Test
    public void testComputeStartOfNextDay_ExactMidnight() {
        // 2021‑07‑01 00:00:00.000 → 2021‑07‑02 00:00:00.000
        long now = epoch(2021, Calendar.JULY, 1, 0, 0, 0, 0);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);
        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        long expected = cal.getTimeInMillis();
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now));
    }

    /* ----------------------------------------------------------------------
     * computeStartOfNextWeek
     * ---------------------------------------------------------------------- */
    @Test
    public void testComputeStartOfNextWeek_Basic() {
        // Choose a date that is clearly inside a week: 2021‑08‑18 (Wednesday)
        long now = epoch(2021, Calendar.AUGUST, 18, 10, 20, 30, 400);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);

        // Expected: first day of the current week at 00:00:00.000, then +1 week
        int firstDay = cal.getFirstDayOfWeek(); // locale dependent (Sunday or Monday)
        cal.set(Calendar.DAY_OF_WEEK, firstDay);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.WEEK_OF_YEAR, 1);
        long expected = cal.getTimeInMillis();

        assertEquals(expected, TimeUtil.computeStartOfNextWeek(now));
    }

    @Test
    public void testComputeStartOfNextWeek_EndOfYear() {
        // 2021‑12‑31 (Friday) – the next week should start on the first day of week
        // of the following year.
        long now = epoch(2021, Calendar.DECEMBER, 31, 23, 45, 0, 123);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);

        int firstDay = cal.getFirstDayOfWeek();
        cal.set(Calendar.DAY_OF_WEEK, firstDay);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.WEEK_OF_YEAR, 1);
        long expected = cal.getTimeInMillis();

        assertEquals(expected, TimeUtil.computeStartOfNextWeek(now));
    }

    /* ----------------------------------------------------------------------
     * computeStartOfNextMonth
     * ---------------------------------------------------------------------- */
    @Test
    public void testComputeStartOfNextMonth_Normal() {
        // 2021‑01‑15 → 2021‑02‑01 00:00:00.000
        long now = epoch(2021, Calendar.JANUARY, 15, 12, 34, 56, 789);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);
        cal.set(Calendar.DATE, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MONTH, 1);
        long expected = cal.getTimeInMillis();

        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    @Test
    public void testComputeStartOfNextMonth_EndOfYear() {
        // 2021‑12‑31 → 2022‑01‑01 00:00:00.000
        long now = epoch(2021, Calendar.DECEMBER, 31, 23, 59, 59, 999);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);
        cal.set(Calendar.DATE, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MONTH, 1);
        long expected = cal.getTimeInMillis();

        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    @Test
    public void testComputeStartOfNextMonth_FebruaryNonLeapYear() {
        // 2021‑02‑28 → 2021‑03‑01 00:00:00.000 (non‑leap year)
        long now = epoch(2021, Calendar.FEBRUARY, 28, 5, 6, 7, 8);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);
        cal.set(Calendar.DATE, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MONTH, 1);
        long expected = cal.getTimeInMillis();

        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    /* ----------------------------------------------------------------------
     * Additional sanity checks – negative timestamps (before epoch)
     * ---------------------------------------------------------------------- */
    @Test
    public void testComputeStartOfNextSecond_NegativeTimestamp() {
        long now = -12345L; // 1969‑12‑31 23:59:47.655 UTC
        long expected = ((now / 1000) + 1) * 1000;
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    @Test
    public void testComputeStartOfNextMinute_NegativeTimestamp() {
        long now = -12345L;
        long expected = ((now / (60 * 1000)) + 1) * 60 * 1000;
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));
    }
}
