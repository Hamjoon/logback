package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimeUtilTest {

    private TimeZone originalTimeZone;

    @Before
    public void setUp() {
        // Preserve the original default time‑zone so we can restore it after each test.
        originalTimeZone = TimeZone.getDefault();
    }

    @After
    public void tearDown() {
        TimeZone.setDefault(originalTimeZone);
    }

    /**
     * Helper that builds a Calendar in the *current* default time‑zone,
     * sets it to the supplied epoch milli, clears the fields that the
     * corresponding TimeUtil method zeroes out and then adds the required
     * unit.  The result is the expected value for that method.
     */
    private long expectedNextSecond(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.SECOND, 1);
        return cal.getTimeInMillis();
    }

    private long expectedNextMinute(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.add(Calendar.MINUTE, 1);
        return cal.getTimeInMillis();
    }

    private long expectedNextHour(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.add(Calendar.HOUR_OF_DAY, 1);
        return cal.getTimeInMillis();
    }

    private long expectedNextDay(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        return cal.getTimeInMillis();
    }

    private long expectedNextWeek(long now) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date(now));
        // Align to the first day of the current week according to the default locale
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.WEEK_OF_YEAR, 1);
        return cal.getTimeInMillis();
    }

    private long expectedNextMonth(long now) {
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

    // ------------------------------------------------------------------------
    // Basic functionality tests (typical use cases)
    // ------------------------------------------------------------------------

    @Test
    public void testComputeStartOfNextSecond_Typical() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now = 1_600_000_000_123L; // 2020‑09‑13T12:26:40.123Z
        long expected = expectedNextSecond(now);
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    @Test
    public void testComputeStartOfNextMinute_Typical() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now = 1_600_000_000_123L;
        long expected = expectedNextMinute(now);
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));
    }

    @Test
    public void testComputeStartOfNextHour_Typical() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now = 1_600_000_000_123L;
        long expected = expectedNextHour(now);
        assertEquals(expected, TimeUtil.computeStartOfNextHour(now));
    }

    @Test
    public void testComputeStartOfNextDay_Typical() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now = 1_600_000_000_123L;
        long expected = expectedNextDay(now);
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now));
    }

    @Test
    public void testComputeStartOfNextWeek_Typical() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now = 1_600_000_000_123L;
        long expected = expectedNextWeek(now);
        assertEquals(expected, TimeUtil.computeStartOfNextWeek(now));
    }

    @Test
    public void testComputeStartOfNextMonth_Typical() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now = 1_600_000_000_123L;
        long expected = expectedNextMonth(now);
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));
    }

    // ------------------------------------------------------------------------
    // Edge‑case tests
    // ------------------------------------------------------------------------

    @Test
    public void testComputeStartOfNextSecond_Epoch() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now = 0L; // 1970‑01‑01T00:00:00.000Z
        long expected = expectedNextSecond(now);
        assertEquals(expected, TimeUtil.computeStartOfNextSecond(now));
    }

    @Test
    public void testComputeStartOfNextMinute_Epoch() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now = 0L;
        long expected = expectedNextMinute(now);
        assertEquals(expected, TimeUtil.computeStartOfNextMinute(now));
    }

    @Test
    public void testComputeStartOfNextHour_Epoch() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now = 0L;
        long expected = expectedNextHour(now);
        assertEquals(expected, TimeUtil.computeStartOfNextHour(now));
    }

    @Test
    public void testComputeStartOfNextDay_Epoch() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now = 0L;
        long expected = expectedNextDay(now);
        assertEquals(expected, TimeUtil.computeStartOfNextDay(now));
    }

    @Test
    public void testComputeStartOfNextMonth_EndOfJanuary() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // 2021‑01‑31 23:59:59.999
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2021, Calendar.JANUARY, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long now = cal.getTimeInMillis();

        long expected = expectedNextMonth(now);
        assertEquals(expected, TimeUtil.computeStartOfNextMonth(now));

        // Verify that the resulting month is February 1st 00:00:00.000
        Calendar result = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        result.setTimeInMillis(TimeUtil.computeStartOfNextMonth(now));
        assertEquals(2021, result.get(Calendar.YEAR));
        assertEquals(Calendar.FEBRUARY, result.get(Calendar.MONTH));
        assertEquals(1, result.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, result.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, result.get(Calendar.MINUTE));
        assertEquals(0, result.get(Calendar.SECOND));
        assertEquals(0, result.get(Calendar.MILLISECOND));
    }

    @Test
    public void testComputeStartOfNextDay_DaylightSavingTransition() {
        // Use a zone that has a DST “spring forward” transition (e.g., New York)
        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        TimeZone.setDefault(ny);

        // 2021‑03‑14 01:59:30.500 (just before the DST jump at 02:00 → 03:00)
        Calendar cal = Calendar.getInstance(ny);
        cal.set(2021, Calendar.MARCH, 14, 1, 59, 30);
        cal.set(Calendar.MILLISECOND, 500);
        long now = cal.getTimeInMillis();

        long expected = expectedNextDay(now);
        long actual = TimeUtil.computeStartOfNextDay(now);
        assertEquals(expected, actual);

        // The result must be midnight of the next calendar day (2021‑03‑15 00:00)
        Calendar result = Calendar.getInstance(ny);
        result.setTimeInMillis(actual);
        assertEquals(2021, result.get(Calendar.YEAR));
        assertEquals(Calendar.MARCH, result.get(Calendar.MONTH));
        assertEquals(15, result.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, result.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, result.get(Calendar.MINUTE));
        assertEquals(0, result.get(Calendar.SECOND));
        assertEquals(0, result.get(Calendar.MILLISECOND));
    }

    @Test
    public void testComputeStartOfNextWeek_FirstDayOfWeekIsMonday() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // Force Monday as first day of week regardless of locale
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        cal.set(2021, Calendar.SEPTEMBER, 15, 10, 20, 30); // Wednesday
        long now = cal.getTimeInMillis();

        // Compute expected manually respecting Monday as first day
        Calendar expectedCal = (Calendar) cal.clone();
        expectedCal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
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
    public void testComputeStartOfNextSecond_NearLongMaxValue() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // Choose a value that is safely far enough from Long.MAX_VALUE to avoid overflow in Calendar.
        long now = Long.MAX_VALUE - 10_000L; // ~10 seconds before overflow
        long expected = expectedNextSecond(now);
        long actual = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(expected, actual);
    }

    @Test
    public void testComputeStartOfNextMinute_NegativeTimestamp() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // 1969‑12‑31 23:58:45.250 UTC (negative epoch)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(1969, Calendar.DECEMBER, 31, 23, 58, 45);
        cal.set(Calendar.MILLISECOND, 250);
        long now = cal.getTimeInMillis(); // should be negative
        assertTrue("Timestamp should be negative", now < 0);

        long expected = expectedNextMinute(now);
        long actual = TimeUtil.computeStartOfNextMinute(now);
        assertEquals(expected, actual);
    }

    // ------------------------------------------------------------------------
    // Consistency tests – the returned value must be a multiple of the unit
    // ------------------------------------------------------------------------

    @Test
    public void testResultIsAlignedToSecondBoundary() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now = System.currentTimeMillis();
        long next = TimeUtil.computeStartOfNextSecond(now);
        assertEquals(0, next % 1000);
    }

    @Test
    public void testResultIsAlignedToMinuteBoundary() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now = System.currentTimeMillis();
        long next = TimeUtil.computeStartOfNextMinute(now);
        assertEquals(0, next % (60 * 1000));
    }

    @Test
    public void testResultIsAlignedToHourBoundary() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now = System.currentTimeMillis();
        long next = TimeUtil.computeStartOfNextHour(now);
        assertEquals(0, next % (60 * 60 * 1000));
    }

    @Test
    public void testResultIsAlignedToDayBoundary() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now = System.currentTimeMillis();
        long next = TimeUtil.computeStartOfNextDay(now);
        assertEquals(0, next % (24L * 60 * 60 * 1000));
    }

    @Test
    public void testResultIsAlignedToWeekBoundary() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now = System.currentTimeMillis();
        long next = TimeUtil.computeStartOfNextWeek(now);
        // A week is a multiple of 7 days; check that the remainder when divided by a week is zero.
        assertEquals(0, next % (7L * 24 * 60 * 60 * 1000));
    }

    @Test
    public void testResultIsAlignedToMonthBoundary() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        long now = System.currentTimeMillis();
        long next = TimeUtil.computeStartOfNextMonth(now);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(next);
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MILLISECOND));
    }
}
