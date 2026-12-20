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
     * All tests are executed in UTC and with a deterministic Locale (US) so that
     * the first day of week is always {@code Calendar.SUNDAY}. This eliminates
     * variations caused by the host machine's default time‑zone or locale.
     */
    @BeforeClass
    public static void setUpClass() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        Locale.setDefault(Locale.US);
    }

    /** Helper to build an epoch millisecond value for the given calendar fields. */
    private static long epoch(int year, int month, int day,
                              int hour, int minute, int second, int millisecond) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setLenient(false);
        cal.clear();
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millisecond);
        return cal.getTimeInMillis();
    }

    @Test
    public void testComputeStartOfNextSecond_MidSecond() {
        long now = epoch(2021, Calendar.MARCH, 15, 12, 34, 56, 789);
        long expected = epoch(2021, Calendar.MARCH, 15, 12, 34, 57, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    @Test
    public void testComputeStartOfNextSecond_ExactSecond() {
        long now = epoch(2021, Calendar.MARCH, 15, 12, 34, 56, 0);
        long expected = epoch(2021, Calendar.MARCH, 15, 12, 34, 57, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    @Test
    public void testComputeStartOfNextMinute_MidMinute() {
        long now = epoch(2021, Calendar.MARCH, 15, 12, 34, 56, 789);
        long expected = epoch(2021, Calendar.MARCH, 15, 12, 35, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));
    }

    @Test
    public void testComputeStartOfNextMinute_ExactMinute() {
        long now = epoch(2021, Calendar.MARCH, 15, 12, 34, 0, 0);
        long expected = epoch(2021, Calendar.MARCH, 15, 12, 35, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));
    }

    @Test
    public void testComputeStartOfNextHour_MidHour() {
        long now = epoch(2021, Calendar.MARCH, 15, 12, 34, 56, 789);
        long expected = epoch(2021, Calendar.MARCH, 15, 13, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextHour(now));
    }

    @Test
    public void testComputeStartOfNextHour_ExactHour() {
        long now = epoch(2021, Calendar.MARCH, 15, 13, 0, 0, 0);
        long expected = epoch(2021, Calendar.MARCH, 15, 14, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextHour(now));
    }

    @Test
    public void testComputeStartOfNextDay_NormalDay() {
        long now = epoch(2021, Calendar.MARCH, 14, 15, 30, 45, 123);
        long expected = epoch(2021, Calendar.MARCH, 15, 0, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now));
    }

    @Test
    public void testComputeStartOfNextDay_EndOfMonth() {
        long now = epoch(2021, Calendar.JANUARY, 31, 23, 59, 59, 999);
        long expected = epoch(2021, Calendar.FEBRUARY, 1, 0, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now));
    }

    @Test
    public void testComputeStartOfNextDay_LeapYear_Feb29() {
        long now = epoch(2020, Calendar.FEBRUARY, 28, 10, 0, 0, 0);
        long expected = epoch(2020, Calendar.FEBRUARY, 29, 0, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now));
    }

    @Test
    public void testComputeStartOfNextDay_EndOfYear() {
        long now = epoch(2020, Calendar.DECEMBER, 31, 23, 59, 59, 999);
        long expected = epoch(2021, Calendar.JANUARY, 1, 0, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now));
    }

    @Test
    public void testComputeStartOfNextWeek_MiddleOfWeek() {
        // Wednesday, 10 March 2021 12:34:56.789 UTC
        long now = epoch(2021, Calendar.MARCH, 10, 12, 34, 56, 789);
        // First day of week = Sunday, so next week starts on Sunday 14 March 2021 00:00:00.000
        long expected = epoch(2021, Calendar.MARCH, 14, 0, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextWeek(now));
    }

    @Test
    public void testComputeStartOfNextWeek_OnFirstDayAtMidnight() {
        // Sunday, 7 March 2021 00:00:00.000 UTC (first day of week)
        long now = epoch(2021, Calendar.MARCH, 7, 0, 0, 0, 0);
        // Next week should be Sunday 14 March 2021 00:00:00.000
        long expected = epoch(2021, Calendar.MARCH, 14, 0, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextWeek(now));
    }

    @Test
    public void testComputeStartOfNextMonth_NormalMonth() {
        long now = epoch(2021, Calendar.JANUARY, 15, 12, 34, 56, 789);
        long expected = epoch(2021, Calendar.FEBRUARY, 1, 0, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    @Test
    public void testComputeStartOfNextMonth_EndOfYear() {
        long now = epoch(2021, Calendar.DECEMBER, 31, 23, 59, 59, 999);
        long expected = epoch(2022, Calendar.JANUARY, 1, 0, 0, 0, 0);
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    @Test
    public void testAllFieldsZeroedInResult_Second() {
        long now = epoch(2022, Calendar.APRIL, 5, 8, 15, 30, 456);
        long result = TimeUtil.computeStartOfNextSecond(now);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(result);
        assertEquals(0, cal.get(Calendar.MILLISECOND));
        assertEquals(0, cal.get(Calendar.SECOND) % 60); // second should be 0 after the rollover
    }

    @Test
    public void testAllFieldsZeroedInResult_Minute() {
        long now = epoch(2022, Calendar.APRIL, 5, 8, 15, 30, 456);
        long result = TimeUtil.computeStartOfNextMinute(now);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(result);
        assertEquals(0, cal.get(Calendar.MILLISECOND));
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MINUTE) % 60); // minute should be 0 after the rollover
    }

    @Test
    public void testAllFieldsZeroedInResult_Hour() {
        long now = epoch(2022, Calendar.APRIL, 5, 8, 15, 30, 456);
        long result = TimeUtil.computeStartOfNextHour(now);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(result);
        assertEquals(0, cal.get(Calendar.MILLISECOND));
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY) % 24); // hour should be 0 after the rollover
    }

    @Test
    public void testAllFieldsZeroedInResult_Day() {
        long now = epoch(2022, Calendar.APRIL, 5, 8, 15, 30, 456);
        long result = TimeUtil.computeStartOfNextDay(now);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(result);
        assertEquals(0, cal.get(Calendar.MILLISECOND));
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testAllFieldsZeroedInResult_Week() {
        long now = epoch(2022, Calendar.APRIL, 5, 8, 15, 30, 456); // Tuesday
        long result = TimeUtil.computeStartOfNextWeek(now);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(result);
        assertEquals(0, cal.get(Calendar.MILLISECOND));
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY));
        // Verify that the day is the first day of week (Sunday)
        assertEquals(Calendar.SUNDAY, cal.get(Calendar.DAY_OF_WEEK));
    }

    @Test
    public void testAllFieldsZeroedInResult_Month() {
        long now = epoch(2022, Calendar.APRIL, 5, 8, 15, 30, 456);
        long result = TimeUtil.computeStartOfNextMonth(now);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(result);
        assertEquals(0, cal.get(Calendar.MILLISECOND));
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(1, cal.get(Calendar.DATE));
    }
}
