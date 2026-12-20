package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;

/**
 * Comprehensive JUnit‑4 tests for {@link TimeUtil}.
 *
 * The tests cover normal cases as well as boundary conditions such as:
 * <ul>
 *   <li>exactly on a second / minute / hour boundary</li>
 *   <li>the last millisecond of a day, month and year</li>
 *   <li>leap‑year February</li>
 *   <li>week calculations with respect to the locale‑specific first day of week</li>
 * </ul>
 *
 * All expectations are computed with plain {@link Calendar} logic that mirrors the
 * implementation in {@code TimeUtil}.  This guarantees that the test does not
 * depend on the implementation under test while still checking that the
 * returned timestamps are the correct “start of next …” moments.
 */
public class TimeUtilTest {

    /** Helper that creates a Calendar set to the supplied fields (millisecond precision). */
    private Calendar mkCal(int year, int month /* 0‑based */, int day,
                          int hour, int minute, int second, int millisecond) {
        Calendar c = Calendar.getInstance();
        c.setLenient(false);
        c.clear();
        c.set(year, month, day, hour, minute, second);
        c.set(Calendar.MILLISECOND, millisecond);
        return c;
    }

    @Test
    public void testComputeStartOfNextSecond_Basic() {
        // 2022‑08‑15 12:34:56.123  →  2022‑08‑15 12:34:57.000
        Calendar base = mkCal(2022, Calendar.AUGUST, 15, 12, 34, 56, 123);
        long now = base.getTimeInMillis();

        long expected = ((now / 1000) * 1000) + 1000; // floor to second then add 1 s
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals("Next second start is wrong", expected, actual);
    }

    @Test
    public void testComputeStartOfNextSecond_OnBoundary() {
        // Exactly on a second boundary: 2022‑01‑01 00:00:00.000 → 00:00:01.000
        Calendar base = mkCal(2022, Calendar.JANUARY, 1, 0, 0, 0, 0);
        long now = base.getTimeInMillis();

        long expected = now + 1000;
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMinute_Basic() {
        // 2022‑03‑10 14:22:45.999 → 2022‑03‑10 14:23:00.000
        Calendar base = mkCal(2022, Calendar.MARCH, 10, 14, 22, 45, 999);
        long now = base.getTimeInMillis();

        long minuteMillis = 60 * 1000L;
        long expected = ((now / minuteMillis) * minuteMillis) + minuteMillis;
        long actual = TimeUtil.computeStartOfNextMinute(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMinute_OnBoundary() {
        // Exactly on a minute boundary: 2022‑06‑30 23:59:00.000 → 2022‑07‑01 00:00:00.000
        Calendar base = mkCal(2022, Calendar.JUNE, 30, 23, 59, 0, 0);
        long now = base.getTimeInMillis();

        Calendar expectedCal = (Calendar) base.clone();
        expectedCal.add(Calendar.MINUTE, 1);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        long expected = expectedCal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextMinute(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextHour_Basic() {
        // 2021‑12‑31 22:15:30.400 → 2021‑12‑31 23:00:00.000
        Calendar base = mkCal(2021, Calendar.DECEMBER, 31, 22, 15, 30, 400);
        long now = base.getTimeInMillis();

        long hourMillis = 60 * 60 * 1000L;
        long expected = ((now / hourMillis) * hourMillis) + hourMillis;
        long actual = TimeUtil.computeStartOfNextHour(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextHour_EndOfDay() {
        // 2021‑12‑31 23:59:59.999 → 2022‑01‑01 00:00:00.000
        Calendar base = mkCal(2021, Calendar.DECEMBER, 31, 23, 59, 59, 999);
        long now = base.getTimeInMillis();

        Calendar expectedCal = Calendar.getInstance();
        expectedCal.setTimeInMillis(now);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.add(Calendar.HOUR, 1);
        long expected = expectedCal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextHour(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextDay_Basic() {
        // 2022‑02‑27 10:20:30.400 → 2022‑02‑28 00:00:00.000
        Calendar base = mkCal(2022, Calendar.FEBRUARY, 27, 10, 20, 30, 400);
        long now = base.getTimeInMillis();

        Calendar expectedCal = Calendar.getInstance();
        expectedCal.setTimeInMillis(now);
        expectedCal.add(Calendar.DAY_OF_MONTH, 1);
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        long expected = expectedCal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextDay_EndOfMonth() {
        // 2021‑01‑31 23:59:59.999 → 2021‑02‑01 00:00:00.000
        Calendar base = mkCal(2021, Calendar.JANUARY, 31, 23, 59, 59, 999);
        long now = base.getTimeInMillis();

        Calendar expectedCal = Calendar.getInstance();
        expectedCal.setTimeInMillis(now);
        expectedCal.add(Calendar.DAY_OF_MONTH, 1);
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        long expected = expectedCal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextWeek_Basic() {
        // Pick a Wednesday in a known week.
        Calendar base = mkCal(2022, Calendar.SEPTEMBER, 14, 12, 34, 56, 789); // 2022‑09‑14 is Wednesday
        long now = base.getTimeInMillis();

        Calendar expectedCal = Calendar.getInstance();
        expectedCal.setTimeInMillis(now);
        // Move to the first day of the current week (locale specific)
        expectedCal.set(Calendar.DAY_OF_WEEK, expectedCal.getFirstDayOfWeek());
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        // Add one week
        expectedCal.add(Calendar.WEEK_OF_YEAR, 1);
        long expected = expectedCal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextWeek_CrossYear() {
        // 2021‑12‑31 (Friday). The next week should start on the first day of week of 2022.
        Calendar base = mkCal(2021, Calendar.DECEMBER, 31, 15, 0, 0, 0);
        long now = base.getTimeInMillis();

        Calendar expectedCal = Calendar.getInstance();
        expectedCal.setTimeInMillis(now);
        expectedCal.set(Calendar.DAY_OF_WEEK, expectedCal.getFirstDayOfWeek());
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expectedCal.add(Calendar.WEEK_OF_YEAR, 1);
        long expected = expectedCal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMonth_Basic() {
        // 2022‑04‑15 08:30 → 2022‑05‑01 00:00
        Calendar base = mkCal(2022, Calendar.APRIL, 15, 8, 30, 0, 0);
        long now = base.getTimeInMillis();

        Calendar expectedCal = Calendar.getInstance();
        expectedCal.setTimeInMillis(now);
        expectedCal.set(Calendar.DATE, 1);
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expectedCal.add(Calendar.MONTH, 1);
        long expected = expectedCal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMonth_EndOfYear() {
        // 2021‑12‑31 23:59 → 2022‑01‑01 00:00
        Calendar base = mkCal(2021, Calendar.DECEMBER, 31, 23, 59, 59, 999);
        long now = base.getTimeInMillis();

        Calendar expectedCal = Calendar.getInstance();
        expectedCal.setTimeInMillis(now);
        expectedCal.set(Calendar.DATE, 1);
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expectedCal.add(Calendar.MONTH, 1);
        long expected = expectedCal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMonth_FebruaryLeapYear() {
        // 2020‑02‑29 (leap day) → 2020‑03‑01
        Calendar base = mkCal(2020, Calendar.FEBRUARY, 29, 12, 0, 0, 0);
        long now = base.getTimeInMillis();

        Calendar expectedCal = Calendar.getInstance();
        expectedCal.setTimeInMillis(now);
        expectedCal.set(Calendar.DATE, 1);
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expectedCal.add(Calendar.MONTH, 1);
        long expected = expectedCal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testAllMethods_ConsistencyAcrossSameInstant() {
        // Choose a random instant and verify that each “next” boundary is after the previous one.
        Calendar base = mkCal(2023, Calendar.NOVEMBER, 5, 10, 20, 30, 400);
        long now = base.getTimeInMillis();

        long nextSecond = TimeUtil.computeStartOfNextSecond(now);
        long nextMinute = TimeUtil.computeStartOfNextMinute(now);
        long nextHour   = TimeUtil.computeStartOfNextHour(now);
        long nextDay    = TimeUtil.computeStartOfNextDay(now);
        long nextWeek   = TimeUtil.computeStartOfNextWeek(now);
        long nextMonth  = TimeUtil.computeStartOfNextMonth(now);

        assertTrue("Next minute should be >= next second", nextMinute >= nextSecond);
        assertTrue("Next hour should be >= next minute", nextHour >= nextMinute);
        assertTrue("Next day should be >= next hour", nextDay >= nextHour);
        assertTrue("Next week should be >= next day", nextWeek >= nextDay);
        assertTrue("Next month should be >= next week", nextMonth >= nextWeek);
    }
}
