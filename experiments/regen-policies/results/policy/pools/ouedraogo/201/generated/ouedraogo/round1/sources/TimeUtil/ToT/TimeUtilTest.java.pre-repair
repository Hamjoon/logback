package ch.qos.logback.core.util;

import org.junit.BeforeClass;
import org.junit.Test;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TimeUtilTest {

    /**
     * Force a deterministic time‑zone for all tests.  The implementation of
     * {@code TimeUtil} uses {@code Calendar.getInstance()}, which picks up the
     * JVM default time‑zone.  By fixing the default to UTC we avoid variations
     * caused by local DST rules or locale‑specific first‑day‑of‑week settings.
     */
    @BeforeClass
    public static void setUpTimeZone() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    /**
     * Helper that builds a {@code Calendar} set to the given epoch millisecond
     * and then normalises it to the start of the next second/minute/etc. in the
     * same way that the {@code TimeUtil} methods do.  Using the same logic as
     * the class under test guarantees that the expected value is calculated
     * independently of the method we are testing.
     */
    private long expectedStartOfNextSecond(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.SECOND, 1);
        return cal.getTime().getTime();
    }

    private long expectedStartOfNextMinute(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.add(Calendar.MINUTE, 1);
        return cal.getTime().getTime();
    }

    private long expectedStartOfNextHour(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.add(Calendar.HOUR, 1);
        return cal.getTime().getTime();
    }

    private long expectedStartOfNextDay(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        return cal.getTime().getTime();
    }

    private long expectedStartOfNextWeek(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.WEEK_OF_YEAR, 1);
        return cal.getTime().getTime();
    }

    private long expectedStartOfNextMonth(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.DATE, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MONTH, 1);
        return cal.getTime().getTime();
    }

    /* ----------------------------------------------------------------------
     *  Tests for computeStartOfNextSecond
     * ---------------------------------------------------------------------- */

    @Test
    public void computeStartOfNextSecond_typicalCase() {
        // 2021‑03‑14 12:34:56.789 UTC
        long now = 1615725296789L;
        long expected = expectedStartOfNextSecond(now);
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertThat(actual, is(expected));
        // verify that the returned instant has zero milliseconds
        assertThat(actual % 1000, is(0L));
    }

    @Test
    public void computeStartOfNextSecond_edgeAtExactSecondBoundary() {
        // Exactly on a second boundary – milliseconds = 0
        long now = 1609459200000L; // 2021‑01‑01 00:00:00.000 UTC
        long expected = expectedStartOfNextSecond(now);
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertThat(actual, is(expected));
        assertThat(actual % 1000, is(0L));
    }

    @Test
    public void computeStartOfNextSecond_negativeTimestamp() {
        // One millisecond before the Unix epoch
        long now = -1L;
        long expected = expectedStartOfNextSecond(now);
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertThat(actual, is(expected));
    }

    /* ----------------------------------------------------------------------
     *  Tests for computeStartOfNextMinute
     * ---------------------------------------------------------------------- */

    @Test
    public void computeStartOfNextMinute_typicalCase() {
        // 2022‑07‑04 15:23:45.123 UTC
        long now = 1656959025123L;
        long expected = expectedStartOfNextMinute(now);
        long actual = TimeUtil.computeStartOfNextMinute(now);
        assertThat(actual, is(expected));
        // milliseconds, seconds must be zero
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(actual);
        assertThat(cal.get(Calendar.MILLISECOND), is(0));
        assertThat(cal.get(Calendar.SECOND), is(0));
    }

    @Test
    public void computeStartOfNextMinute_atMinuteBoundary() {
        // 2022‑12‑31 23:59:00.000 UTC – next minute rolls over to next hour
        long now = 1672531140000L;
        long expected = expectedStartOfNextMinute(now);
        long actual = TimeUtil.computeStartOfNextMinute(now);
        assertThat(actual, is(expected));
    }

    @Test
    public void computeStartOfNextMinute_endOfYear() {
        // 2020‑12‑31 23:59:59.999 UTC – next minute should be 2021‑01‑01 00:00:00.000
        long now = 1609459199999L;
        long expected = expectedStartOfNextMinute(now);
        long actual = TimeUtil.computeStartOfNextMinute(now);
        assertThat(actual, is(expected));
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(actual);
        assertThat(cal.get(Calendar.YEAR), is(2021));
        assertThat(cal.get(Calendar.MONTH), is(Calendar.JANUARY));
        assertThat(cal.get(Calendar.DAY_OF_MONTH), is(1));
        assertThat(cal.get(Calendar.HOUR_OF_DAY), is(0));
        assertThat(cal.get(Calendar.MINUTE), is(0));
        assertThat(cal.get(Calendar.SECOND), is(0));
        assertThat(cal.get(Calendar.MILLISECOND), is(0));
    }

    /* ----------------------------------------------------------------------
     *  Tests for computeStartOfNextHour
     * ---------------------------------------------------------------------- */

    @Test
    public void computeStartOfNextHour_typicalCase() {
        // 2023‑05‑10 10:15:30.555 UTC
        long now = 1683717330555L;
        long expected = expectedStartOfNextHour(now);
        long actual = TimeUtil.computeStartOfNextHour(now);
        assertThat(actual, is(expected));
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(actual);
        assertThat(cal.get(Calendar.MINUTE), is(0));
        assertThat(cal.get(Calendar.SECOND), is(0));
        assertThat(cal.get(Calendar.MILLISECOND), is(0));
    }

    @Test
    public void computeStartOfNextHour_atHourBoundary() {
        // 2023‑03‑26 01:00:00.000 UTC – next hour is 02:00
        long now = 1679788800000L;
        long expected = expectedStartOfNextHour(now);
        long actual = TimeUtil.computeStartOfNextHour(now);
        assertThat(actual, is(expected));
    }

    @Test
    public void computeStartOfNextHour_dayWrap() {
        // 2022‑02‑28 23:45:00.000 UTC – next hour should be 2022‑03‑01 00:00:00.000
        long now = 1646093100000L;
        long expected = expectedStartOfNextHour(now);
        long actual = TimeUtil.computeStartOfNextHour(now);
        assertThat(actual, is(expected));
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(actual);
        assertThat(cal.get(Calendar.YEAR), is(2022));
        assertThat(cal.get(Calendar.MONTH), is(Calendar.MARCH));
        assertThat(cal.get(Calendar.DAY_OF_MONTH), is(1));
        assertThat(cal.get(Calendar.HOUR_OF_DAY), is(0));
    }

    /* ----------------------------------------------------------------------
     *  Tests for computeStartOfNextDay
     * ---------------------------------------------------------------------- */

    @Test
    public void computeStartOfNextDay_typicalCase() {
        // 2021‑08‑15 13:27:45.999 UTC
        long now = 1629026865999L;
        long expected = expectedStartOfNextDay(now);
        long actual = TimeUtil.computeStartOfNextDay(now);
        assertThat(actual, is(expected));
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(actual);
        assertThat(cal.get(Calendar.HOUR_OF_DAY), is(0));
        assertThat(cal.get(Calendar.MINUTE), is(0));
        assertThat(cal.get(Calendar.SECOND), is(0));
        assertThat(cal.get(Calendar.MILLISECOND), is(0));
    }

    @Test
    public void computeStartOfNextDay_endOfMonth() {
        // 2021‑01‑31 23:59:59.999 UTC – next day is 2021‑02‑01 00:00:00.000
        long now = 1612137599999L;
        long expected = expectedStartOfNextDay(now);
        long actual = TimeUtil.computeStartOfNextDay(now);
        assertThat(actual, is(expected));
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(actual);
        assertThat(cal.get(Calendar.YEAR), is(2021));
        assertThat(cal.get(Calendar.MONTH), is(Calendar.FEBRUARY));
        assertThat(cal.get(Calendar.DAY_OF_MONTH), is(1));
    }

    @Test
    public void computeStartOfNextDay_leapYearFeb29() {
        // 2020‑02‑28 12:00:00.000 UTC – next day should be 2020‑02‑29
        long now = 1582872000000L;
        long expected = expectedStartOfNextDay(now);
        long actual = TimeUtil.computeStartOfNextDay(now);
        assertThat(actual, is(expected));
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(actual);
        assertThat(cal.get(Calendar.YEAR), is(2020));
        assertThat(cal.get(Calendar.MONTH), is(Calendar.FEBRUARY));
        assertThat(cal.get(Calendar.DAY_OF_MONTH), is(29));
    }

    /* ----------------------------------------------------------------------
     *  Tests for computeStartOfNextWeek
     * ---------------------------------------------------------------------- */

    @Test
    public void computeStartOfNextWeek_typicalCase() {
        // 2021‑09‑15 (Wednesday) 10:20:30.400 UTC
        long now = 1631692830400L;
        long expected = expectedStartOfNextWeek(now);
        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertThat(actual, is(expected));
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(actual);
        // Verify that we are on the first day of week at midnight
        assertThat(cal.get(Calendar.HOUR_OF_DAY), is(0));
        assertThat(cal.get(Calendar.MINUTE), is(0));
        assertThat(cal.get(Calendar.SECOND), is(0));
        assertThat(cal.get(Calendar.MILLISECOND), is(0));
        assertThat(cal.get(Calendar.DAY_OF_WEEK), is(cal.getFirstDayOfWeek()));
    }

    @Test
    public void computeStartOfNextWeek_endOfYearCrossing() {
        // 2021‑12‑31 (Friday) 23:59:59.999 UTC – next week should start on Monday 2022‑01‑03
        long now = 1640995199999L;
        long expected = expectedStartOfNextWeek(now);
        long actual = TimeUtil.computeStartOfNextWeek(now);
        assertThat(actual, is(expected));
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(actual);
        assertThat(cal.get(Calendar.YEAR), is(2022));
        // In UTC the first day of week is Monday (value 2)
        assertThat(cal.get(Calendar.DAY_OF_WEEK), is(Calendar.MONDAY));
        assertThat(cal.get(Calendar.MONTH), is(Calendar.JANUARY));
        assertThat(cal.get(Calendar.DAY_OF_MONTH), is(3));
    }

    /* ----------------------------------------------------------------------
     *  Tests for computeStartOfNextMonth
     * ---------------------------------------------------------------------- */

    @Test
    public void computeStartOfNextMonth_typicalCase() {
        // 2021‑04‑15 08:45:12.300 UTC
        long now = 1618477512300L;
        long expected = expectedStartOfNextMonth(now);
        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertThat(actual, is(expected));
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(actual);
        assertThat(cal.get(Calendar.DAY_OF_MONTH), is(1));
        assertThat(cal.get(Calendar.HOUR_OF_DAY), is(0));
        assertThat(cal.get(Calendar.MINUTE), is(0));
        assertThat(cal.get(Calendar.SECOND), is(0));
        assertThat(cal.get(Calendar.MILLISECOND), is(0));
    }

    @Test
    public void computeStartOfNextMonth_endOfYear() {
        // 2021‑12‑15 12:00:00.000 UTC – next month should be 2022‑01‑01 00:00:00.000
        long now = 1639560000000L;
        long expected = expectedStartOfNextMonth(now);
        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertThat(actual, is(expected));
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(actual);
        assertThat(cal.get(Calendar.YEAR), is(2022));
        assertThat(cal.get(Calendar.MONTH), is(Calendar.JANUARY));
        assertThat(cal.get(Calendar.DAY_OF_MONTH), is(1));
    }

    @Test
    public void computeStartOfNextMonth_februaryNonLeapYear() {
        // 2021‑01‑31 23:59:59.999 UTC – next month should be 2021‑02‑01 00:00:00.000
        long now = 1612137599999L;
        long expected = expectedStartOfNextMonth(now);
        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertThat(actual, is(expected));
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(actual);
        assertThat(cal.get(Calendar.YEAR), is(2021));
        assertThat(cal.get(Calendar.MONTH), is(Calendar.FEBRUARY));
        assertThat(cal.get(Calendar.DAY_OF_MONTH), is(1));
    }

    @Test
    public void computeStartOfNextMonth_februaryLeapYear() {
        // 2020‑01‑31 10:00:00.000 UTC – next month should be 2020‑02‑01 00:00:00.000 (leap year)
        long now = 1580455200000L;
        long expected = expectedStartOfNextMonth(now);
        long actual = TimeUtil.computeStartOfNextMonth(now);
        assertThat(actual, is(expected));
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(actual);
        assertThat(cal.get(Calendar.YEAR), is(2020));
        assertThat(cal.get(Calendar.MONTH), is(Calendar.FEBRUARY));
        assertThat(cal.get(Calendar.DAY_OF_MONTH), is(1));
    }
}
