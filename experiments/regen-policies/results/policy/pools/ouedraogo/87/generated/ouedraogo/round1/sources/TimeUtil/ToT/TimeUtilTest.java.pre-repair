package ch.qos.logback.core.util;

import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeUtilTest {

    /**
     * All tests use UTC and the US locale to make the behaviour of {@link Calendar}
     * deterministic regardless of the machine on which the tests run.
     */
    @BeforeClass
    public static void setUpClass() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        Locale.setDefault(Locale.US);
    }

    /* -------------------------------------------------
     *  computeStartOfNextSecond()
     * ------------------------------------------------- */

    @Test
    public void computeStartOfNextSecond_Typical() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.JANUARY, 1, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        long now = cal.getTimeInMillis();

        long expected = ((now / 1000) + 1) * 1000;   // next whole second, millis = 0
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual);
    }

    @Test
    public void computeStartOfNextSecond_ExactlyOnBoundary() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.JANUARY, 1, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        long expected = ((now / 1000) + 1) * 1000;
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual);
    }

    @Test
    public void computeStartOfNextSecond_NegativeTimestamp() {
        long now = -12345L; // before epoch
        long expected = ((now / 1000) + 1) * 1000;
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------
     *  computeStartOfNextMinute()
     * ------------------------------------------------- */

    @Test
    public void computeStartOfNextMinute_Typical() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.FEBRUARY, 15, 12, 34, 45);
        cal.set(Calendar.MILLISECOND, 123);
        long now = cal.getTimeInMillis();

        long expected = ((now / (60 * 1000)) + 1) * 60 * 1000;
        long actual = TimeUtil.computeStartOfNextMinute(now);
        assertEquals(expected, actual);
    }

    @Test
    public void computeStartOfNextMinute_OnMinuteBoundary() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.FEBRUARY, 15, 12, 34, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        long expected = ((now / (60 * 1000)) + 1) * 60 * 1000;
        long actual = TimeUtil.computeStartOfNextMinute(now);
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------
     *  computeStartOfNextHour()
     * ------------------------------------------------- */

    @Test
    public void computeStartOfNextHour_Typical() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 10, 12, 15, 30);
        cal.set(Calendar.MILLISECOND, 400);
        long now = cal.getTimeInMillis();

        long expected = ((now / (60 * 60 * 1000)) + 1) * 60 * 60 * 1000;
        long actual = TimeUtil.computeStartOfNextHour(now);
        assertEquals(expected, actual);
    }

    @Test
    public void computeStartOfNextHour_OnHourBoundary() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 10, 12, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        long expected = ((now / (60 * 60 * 1000)) + 1) * 60 * 60 * 1000;
        long actual = TimeUtil.computeStartOfNextHour(now);
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------
     *  computeStartOfNextDay()
     * ------------------------------------------------- */

    @Test
    public void computeStartOfNextDay_Typical() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.APRIL, 5, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        long now = cal.getTimeInMillis();

        long expected = startOfNextDayViaCalendar(now);
        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual);
    }

    @Test
    public void computeStartOfNextDay_OnMidnight() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.APRIL, 5, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        long expected = startOfNextDayViaCalendar(now);
        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual);
    }

    @Test
    public void computeStartOfNextDay_YearBoundary() {
        Calendar cal = Calendar.getInstance();
        cal.set(2020, Calendar.DECEMBER, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long now = cal.getTimeInMillis();

        long expected = startOfNextDayViaCalendar(now);
        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------
     *  computeStartOfNextWeek()
     * ------------------------------------------------- */

    @Test
    public void computeStartOfNextWeek_Typical() {
        Calendar cal = Calendar.getInstance();
        // Wednesday, 2022‑03‑02 10:20:30.400
        cal.set(2022, Calendar.MARCH, 2, 10, 20, 30);
        cal.set(Calendar.MILLISECOND, 400);
        long now = cal.getTimeInMillis();

        long expected = startOfNextWeekViaCalendar(now);
        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertEquals(expected, actual);
    }

    @Test
    public void computeStartOfNextWeek_OnFirstDayMidnight() {
        Calendar cal = Calendar.getInstance();
        // Assuming US locale: first day of week = SUNDAY
        cal.set(2022, Calendar.MARCH, 6, 0, 0, 0); // Sunday
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        long expected = startOfNextWeekViaCalendar(now);
        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------
     *  computeStartOfNextMonth()
     * ------------------------------------------------- */

    @Test
    public void computeStartOfNextMonth_Typical() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MAY, 15, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        long now = cal.getTimeInMillis();

        long expected = startOfNextMonthViaCalendar(now);
        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual);
    }

    @Test
    public void computeStartOfNextMonth_OnFirstDayMidnight() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MAY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        long expected = startOfNextMonthViaCalendar(now);
        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual);
    }

    @Test
    public void computeStartOfNextMonth_YearEnd() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.DECEMBER, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long now = cal.getTimeInMillis();

        long expected = startOfNextMonthViaCalendar(now);
        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------
     *  Helper methods that mimic the algorithm used in TimeUtil
     *  (they are deliberately separate from the class under test)
     * ------------------------------------------------- */

    private static long startOfNextDayViaCalendar(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        return cal.getTimeInMillis();
    }

    private static long startOfNextWeekViaCalendar(long now) {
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

    private static long startOfNextMonthViaCalendar(long now) {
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
