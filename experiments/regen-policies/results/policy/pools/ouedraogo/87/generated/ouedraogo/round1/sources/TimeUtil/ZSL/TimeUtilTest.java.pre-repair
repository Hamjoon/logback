package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.Locale;

/**
 * Comprehensive JUnit‑4 test suite for {@link TimeUtil}.
 * <p>
 * The tests deliberately use only the public API of {@link TimeUtil}
 * and the standard JDK classes that appear in its source file.
 * No mocking frameworks are required.
 * </p>
 */
public class TimeUtilTest {

    // Force a deterministic environment for all tests.
    static {
        // Use UTC to avoid DST or offset surprises.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // US locale makes the first day of week Sunday (as expected by the
        // computeStartOfNextWeek implementation).
        Locale.setDefault(Locale.US);
    }

    @Test
    public void testComputeStartOfNextSecond() {
        // 2022‑03‑14 15:09:26.123 UTC
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2022, Calendar.MARCH, 14, 15, 9, 26);
        cal.set(Calendar.MILLISECOND, 123);
        long now = cal.getTimeInMillis();

        // Expected: round down to the nearest second, then add one second.
        long expected = now - (now % 1000) + 1000;

        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals("Start of next second is wrong", expected, actual);
        assertTrue("Result must be after the input timestamp", actual > now);
    }

    @Test
    public void testComputeStartOfNextSecondAtExactBoundary() {
        // 2022‑01‑01 00:00:00.000 UTC (exact second boundary)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2022, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        long expected = now + 1000;
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals("Exact‑boundary second computation failed", expected, actual);
    }

    @Test
    public void testComputeStartOfNextMinute() {
        // 2022‑05‑05 10:20:45.987 UTC
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2022, Calendar.MAY, 5, 10, 20, 45);
        cal.set(Calendar.MILLISECOND, 987);
        long now = cal.getTimeInMillis();

        Calendar expectedCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expectedCal.setTimeInMillis(now);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expectedCal.add(Calendar.MINUTE, 1);
        long expected = expectedCal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextMinute(now);
        assertEquals("Start of next minute is wrong", expected, actual);
        assertTrue("Result must be after the input timestamp", actual > now);
    }

    @Test
    public void testComputeStartOfNextHour() {
        // 2022‑12‑31 23:45:30.250 UTC
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2022, Calendar.DECEMBER, 31, 23, 45, 30);
        cal.set(Calendar.MILLISECOND, 250);
        long now = cal.getTimeInMillis();

        Calendar expectedCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expectedCal.setTimeInMillis(now);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expectedCal.add(Calendar.HOUR_OF_DAY, 1);
        long expected = expectedCal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextHour(now);
        assertEquals("Start of next hour is wrong", expected, actual);
    }

    @Test
    public void testComputeStartOfNextDay() {
        // 2023‑02‑28 23:59:59.999 UTC (non‑leap‑year end of February)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.FEBRUARY, 28, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long now = cal.getTimeInMillis();

        Calendar expectedCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expectedCal.setTimeInMillis(now);
        expectedCal.add(Calendar.DAY_OF_MONTH, 1);
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        long expected = expectedCal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals("Start of next day is wrong", expected, actual);
    }

    @Test
    public void testComputeStartOfNextWeek_USLocale_SundayFirst() {
        // US locale → first day of week is Sunday.
        // Choose a Wednesday: 2022‑08‑10 12:34:56.789 UTC
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2022, Calendar.AUGUST, 10, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        long now = cal.getTimeInMillis();

        Calendar expectedCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expectedCal.setTimeInMillis(now);
        expectedCal.set(Calendar.DAY_OF_WEEK, expectedCal.getFirstDayOfWeek());
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expectedCal.add(Calendar.WEEK_OF_YEAR, 1);
        long expected = expectedCal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertEquals("Start of next week is wrong (US locale)", expected, actual);
    }

    @Test
    public void testComputeStartOfNextMonth() {
        // 2021‑01‑31 23:59:59.999 UTC (end of January)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2021, Calendar.JANUARY, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long now = cal.getTimeInMillis();

        Calendar expectedCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expectedCal.setTimeInMillis(now);
        expectedCal.set(Calendar.DATE, 1);
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expectedCal.add(Calendar.MONTH, 1);
        long expected = expectedCal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals("Start of next month is wrong", expected, actual);
    }

    @Test
    public void testAllMethodsMonotonicIncreasing() {
        // A random timestamp to verify ordering across the utilities.
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2022, Calendar.NOVEMBER, 15, 13, 22, 33);
        cal.set(Calendar.MILLISECOND, 444);
        long now = cal.getTimeInMillis();

        long nextSec = TimeUtil.computeStartOfNextSecond(now);
        long nextMin = TimeUtil.computeStartOfNextMinute(now);
        long nextHour = TimeUtil.computeStartOfNextHour(now);
        long nextDay = TimeUtil.computeStartOfNextDay(now);
        long nextWeek = TimeUtil.computeStartOfNextWeek(now);
        long nextMonth = TimeUtil.computeStartOfNextMonth(now);

        // All results must be after the original timestamp.
        assertTrue(nextSec > now);
        assertTrue(nextMin > now);
        assertTrue(nextHour > now);
        assertTrue(nextDay > now);
        assertTrue(nextWeek > now);
        assertTrue(nextMonth > now);

        // Verify the natural ordering from most granular to least granular.
        assertTrue("Second should be before minute", nextSec < nextMin);
        assertTrue("Minute should be before hour", nextMin < nextHour);
        assertTrue("Hour should be before day", nextHour < nextDay);
        assertTrue("Day should be before week", nextDay < nextWeek);
        assertTrue("Week should be before month", nextWeek < nextMonth);
    }
}
