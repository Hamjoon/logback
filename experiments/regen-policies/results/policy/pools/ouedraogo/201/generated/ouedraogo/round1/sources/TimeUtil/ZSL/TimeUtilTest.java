package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeUtilTest {

    /**
     * Force a deterministic environment for all tests:
     * <ul>
     *   <li>UTC time‑zone – eliminates DST / offset variations.</li>
     *   <li>Locale with Monday as the first day of week – makes {@code computeStartOfNextWeek}
     *       behaviour predictable irrespective of the machine on which the tests run.</li>
     * </ul>
     */
    @BeforeClass
    public static void setUpClass() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        Locale.setDefault(Locale.UK);   // UK uses Monday as first day of week
    }

    /* -------------------------------------------------
     * Helper to build a Calendar in the same configuration
     * used by TimeUtil (UTC, default locale).
     * ------------------------------------------------- */
    private static Calendar utcCalendar(long instant) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(new Date(instant));
        return cal;
    }

    @Test
    public void testComputeStartOfNextSecond_basic() {
        // 2021‑01‑01T00:00:00.123Z
        long now = 1609459200123L;
        long expected = 1609459201000L; // 2021‑01‑01T00:00:01.000Z

        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals("Next second start is wrong", expected, actual);
    }

    @Test
    public void testComputeStartOfNextSecond_boundary() {
        // Exactly the last millisecond of a second
        long now = 1609459200999L; // 2021‑01‑01T00:00:00.999Z
        long expected = 1609459201000L; // 2021‑01‑01T00:00:01.000Z

        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMinute_basic() {
        // 2021‑02‑15T13:45:30.456Z
        long now = 1613393130456L;
        // Expected start of next minute: 13:46:00.000
        Calendar cal = utcCalendar(now);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.add(Calendar.MINUTE, 1);
        long expected = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextMinute(now);
        assertEquals(expected, actual);
        // Milliseconds must be zero
        assertEquals(0, actual % 1000);
    }

    @Test
    public void testComputeStartOfNextHour_basic() {
        // 2021‑06‑10T22:15:45.999Z
        long now = 1623347745999L;
        // Expected start of next hour: 23:00:00.000
        Calendar cal = utcCalendar(now);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.add(Calendar.HOUR_OF_DAY, 1);
        long expected = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextHour(now);
        assertEquals(expected, actual);
        // Verify zeroed sub‑hour fields
        Calendar resultCal = utcCalendar(actual);
        assertEquals(0, resultCal.get(Calendar.MINUTE));
        assertEquals(0, resultCal.get(Calendar.SECOND));
        assertEquals(0, resultCal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testComputeStartOfNextDay_basic() {
        // 2021‑12‑31T23:59:59.999Z (last millisecond of the year)
        long now = 1640995199999L;
        // Expected start of next day: 2022‑01‑01T00:00:00.000Z
        Calendar cal = utcCalendar(now);
        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        long expected = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual);
        // Verify zeroed time‑of‑day fields
        Calendar resultCal = utcCalendar(actual);
        assertEquals(0, resultCal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, resultCal.get(Calendar.MINUTE));
        assertEquals(0, resultCal.get(Calendar.SECOND));
        assertEquals(0, resultCal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testComputeStartOfNextWeek_basic() {
        // 2021‑03‑03 (Wednesday) 10:20:30.400 UTC
        long now = 1614756030400L;
        Calendar cal = utcCalendar(now);

        // Compute expected using the same algorithm as the implementation
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek()); // Monday
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.WEEK_OF_YEAR, 1);
        long expected = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertEquals(expected, actual);

        // Verify the result really is the first day of the next week at midnight
        Calendar resultCal = utcCalendar(actual);
        assertEquals(resultCal.getFirstDayOfWeek(), resultCal.get(Calendar.DAY_OF_WEEK));
        assertEquals(0, resultCal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, resultCal.get(Calendar.MINUTE));
        assertEquals(0, resultCal.get(Calendar.SECOND));
        assertEquals(0, resultCal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testComputeStartOfNextMonth_basic() {
        // 2021‑01‑31T23:59:59.999Z (last millisecond of January)
        long now = 1612137599999L;
        Calendar cal = utcCalendar(now);
        cal.set(Calendar.DATE, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MONTH, 1);
        long expected = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual);

        // Verify that the day is the first of the month and time is midnight
        Calendar resultCal = utcCalendar(actual);
        assertEquals(1, resultCal.get(Calendar.DATE));
        assertEquals(0, resultCal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, resultCal.get(Calendar.MINUTE));
        assertEquals(0, resultCal.get(Calendar.SECOND));
        assertEquals(0, resultCal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testComputeStartOfNextMonth_leapYear() {
        // 2020‑02‑29 (leap day) 12:00:00.000 UTC
        long now = 1582977600000L;
        Calendar cal = utcCalendar(now);
        cal.set(Calendar.DATE, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MONTH, 1); // should become 2020‑03‑01
        long expected = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual);
    }
}
