package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.Instant;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendarTest {

    /* --------------------------------------------------------------
     * Helper class to capture the message passed to ContextAwareBase.addInfo()
     * -------------------------------------------------------------- */
    private static class TestContextAware extends ContextAwareBase {
        String lastInfo;

        @Override
        public void addInfo(String msg) {
            this.lastInfo = msg;
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            this.lastInfo = msg;
        }
    }

    /* --------------------------------------------------------------
     * 1. Public constructors & getPeriodicityType()
     * -------------------------------------------------------------- */

    @Test
    public void testConstructor_MillisecondPattern() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss.SSS");
        assertEquals(PeriodicityType.TOP_OF_MILLISECOND, rc.getPeriodicityType());
    }

    @Test
    public void testConstructor_SecondPattern() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss");
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType());
    }

    @Test
    public void testConstructor_MinutePattern() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm");
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rc.getPeriodicityType());
    }

    @Test
    public void testConstructor_HourPattern() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType());
    }

    @Test
    public void testConstructor_DayPattern() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType());
    }

    @Test
    public void testConstructor_WeekPattern() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType());
    }

    @Test
    public void testConstructor_MonthPattern() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        assertEquals(PeriodicityType.TOP_OF_MONTH, rc.getPeriodicityType());
    }

    @Test
    public void testConstructor_WithTimeZoneAndLocale() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Locale locale = Locale.US;
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss", tz, locale);
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType());
        assertEquals(tz, rc.getTimeZone());
        assertEquals(locale, rc.getLocale());
    }

    /* --------------------------------------------------------------
     * 2. computePeriodicityType() – edge case: null pattern
     * -------------------------------------------------------------- */
    @Test
    public void testComputePeriodicity_NullPattern() {
        RollingCalendar rc = new RollingCalendar(null);
        // The constructor calls computePeriodicityType(), which must return ERRONEOUS
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType());
    }

    /* --------------------------------------------------------------
     * 3. isCollisionFree()
     * -------------------------------------------------------------- */
    @Test
    public void testIsCollisionFree_TopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        // For hour based pattern there is no collision for the 12‑hour delta
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_TopOfDay() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // Day based pattern should also be collision‑free
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_Erroneous() {
        RollingCalendar rc = new RollingCalendar(null);
        // When periodicity is ERRONEOUS the default branch returns true
        assertTrue(rc.isCollisionFree());
    }

    /* --------------------------------------------------------------
     * 4. printPeriodicity()
     * -------------------------------------------------------------- */
    @Test
    public void testPrintPeriodicity_TopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        TestContextAware ca = new TestContextAware();
        rc.printPeriodicity(ca);
        assertEquals("Roll-over at the top of every hour.", ca.lastInfo);
    }

    @Test
    public void testPrintPeriodicity_TopOfDay() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TestContextAware ca = new TestContextAware();
        rc.printPeriodicity(ca);
        assertEquals("Roll-over at midnight.", ca.lastInfo);
    }

    @Test
    public void testPrintPeriodicity_Erroneous() {
        RollingCalendar rc = new RollingCalendar(null);
        TestContextAware ca = new TestContextAware();
        rc.printPeriodicity(ca);
        assertEquals("Unknown periodicity.", ca.lastInfo);
    }

    /* --------------------------------------------------------------
     * 5. periodBarriersCrossed() – normal behaviour for each type
     * -------------------------------------------------------------- */
    @Test
    public void testPeriodBarriersCrossed_TopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        long start = Instant.parse("1970-01-01T00:30:00Z").toEpochMilli(); // 30 minutes after epoch
        long end   = Instant.parse("1970-01-01T03:15:00Z").toEpochMilli(); // 3h 15m after epoch
        long barriers = rc.periodBarriersCrossed(start, end);
        // Expected: three whole hour boundaries crossed (0→1, 1→2, 2→3)
        assertEquals(3L, barriers);
    }

    @Test
    public void testPeriodBarriersCrossed_TopOfDay() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        long start = Instant.parse("1970-01-01T12:00:00Z").toEpochMilli();
        long end   = Instant.parse("1970-01-04T08:00:00Z").toEpochMilli();
        long barriers = rc.periodBarriersCrossed(start, end);
        // Days crossed: 3 (01→02, 02→03, 03→04)
        assertEquals(3L, barriers);
    }

    @Test
    public void testPeriodBarriersCrossed_TopOfMonth() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        long start = cal.getTimeInMillis();
        cal.set(2020, Calendar.APRIL, 10, 0, 0, 0);
        long end = cal.getTimeInMillis();
        long barriers = rc.periodBarriersCrossed(start, end);
        // Jan → Feb → Mar → Apr = 3 month boundaries
        assertEquals(3L, barriers);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPeriodBarriersCrossed_StartAfterEnd() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        long start = Instant.parse("1970-01-01T05:00:00Z").toEpochMilli();
        long end   = Instant.parse("1970-01-01T03:00:00Z").toEpochMilli();
        rc.periodBarriersCrossed(start, end);
    }

    /* --------------------------------------------------------------
     * 6. diffInMonths()
     * -------------------------------------------------------------- */
    @Test
    public void testDiffInMonths_TwoMonths() {
        Calendar startCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        startCal.set(2020, Calendar.JANUARY, 5, 0, 0, 0);
        startCal.set(Calendar.MILLISECOND, 0);
        Calendar endCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        endCal.set(2020, Calendar.MARCH, 20, 0, 0, 0);
        endCal.set(Calendar.MILLISECOND, 0);
        int diff = RollingCalendar.diffInMonths(startCal.getTimeInMillis(), endCal.getTimeInMillis());
        assertEquals(2, diff);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDiffInMonths_StartAfterEnd() {
        Calendar startCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        startCal.set(2020, Calendar.MARCH, 1, 0, 0, 0);
        Calendar endCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        endCal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        RollingCalendar.diffInMonths(startCal.getTimeInMillis(), endCal.getTimeInMillis());
    }

    /* --------------------------------------------------------------
     * 7. getEndOfNextNthPeriod() and getNextTriggeringDate()
     * -------------------------------------------------------------- */
    @Test
    public void testGetNextTriggeringDate_TopOfMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm");
        Instant now = Instant.parse("1970-01-01T00:00:45Z");
        Instant next = rc.getNextTriggeringDate(now);
        // Next minute start should be 1970‑01‑01T00:01:00Z
        assertEquals(Instant.parse("1970-01-01T00:01:00Z"), next);
    }

    @Test
    public void testGetEndOfNextNthPeriod_TopOfHour_TwoPeriods() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        Instant now = Instant.parse("1970-01-01T02:15:00Z");
        Instant afterTwo = rc.getEndOfNextNthPeriod(now, 2);
        // Two hour boundaries forward => 04:00
        assertEquals(Instant.parse("1970-01-01T04:00:00Z"), afterTwo);
    }

    /* --------------------------------------------------------------
     * 8. getStartOfCurrentPeriodWithGMTOffsetCorrection()
     * -------------------------------------------------------------- */
    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_UTCOffset() {
        // Pattern that yields TOP_OF_DAY
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // Use a timezone that is UTC+02:00 (no DST at epoch)
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        long now = 0L; // epoch instant
        long corrected = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);
        // Expected: epoch start of day (0) + 2 hours offset = 7200000 ms
        assertEquals(2 * 60 * 60 * 1000L, corrected);
    }

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_DaylightSaving() {
        // Choose a timezone with DST (e.g., Europe/Paris) and a date after DST starts
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        // 2021‑07‑01T12:00:00Z is during DST (+02:00)
        long now = Instant.parse("2021-07-01T12:00:00Z").toEpochMilli();
        long corrected = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);
        // The start of the current UTC day is 2021‑07‑01T00:00:00Z (0 ms offset)
        // Adding the timezone offset (+02:00) gives 7200000 ms
        assertEquals(2 * 60 * 60 * 1000L, corrected);
    }
}
