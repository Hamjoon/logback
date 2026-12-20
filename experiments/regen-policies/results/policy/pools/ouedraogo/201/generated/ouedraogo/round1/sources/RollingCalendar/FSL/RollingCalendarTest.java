package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendarTest {

    /* -------------------------------------------------------------
     * Helper class that records messages sent via ContextAwareBase.
     * ------------------------------------------------------------- */
    private static class RecordingContextAware extends ContextAwareBase {
        final List<String> infos = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        // other addXxx methods are not needed for these tests
    }

    /* -------------------------------------------------------------
     * computePeriodicityType() – exercised through the constructor.
     * ------------------------------------------------------------- */
    @Test
    public void testComputePeriodicityType_Millisecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss.SSS");
        assertEquals(PeriodicityType.TOP_OF_MILLISECOND, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Second() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss");
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Minute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm");
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Hour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Day() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Week() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Month() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        assertEquals(PeriodicityType.TOP_OF_MONTH, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_HalfDay() {
        // pattern with am/pm marker triggers HALF_DAY
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd a");
        assertEquals(PeriodicityType.HALF_DAY, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_NullPattern() {
        RollingCalendar rc = new RollingCalendar(null);
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType());
    }

    /* -------------------------------------------------------------
     * isCollisionFree()
     * ------------------------------------------------------------- */
    @Test
    public void testIsCollisionFree_HourPattern() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_WeekPattern_Collides() {
        // "yyyy-ww" (week number) collides when we add 34 days,
        // therefore isCollisionFree should return false.
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        assertFalse(rc.isCollisionFree());
    }

    /* -------------------------------------------------------------
     * printPeriodicity()
     * ------------------------------------------------------------- */
    @Test
    public void testPrintPeriodicity_Hour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        RecordingContextAware cab = new RecordingContextAware();
        rc.printPeriodicity(cab);
        assertEquals(1, cab.infos.size());
        assertEquals("Roll-over at the top of every hour.", cab.infos.get(0));
    }

    @Test
    public void testPrintPeriodicity_Day() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        RecordingContextAware cab = new RecordingContextAware();
        rc.printPeriodicity(cab);
        assertEquals(1, cab.infos.size());
        assertEquals("Roll-over at midnight.", cab.infos.get(0));
    }

    @Test
    public void testPrintPeriodicity_Erroneous() {
        RollingCalendar rc = new RollingCalendar(null);
        RecordingContextAware cab = new RecordingContextAware();
        rc.printPeriodicity(cab);
        assertEquals(1, cab.infos.size());
        assertEquals("Unknown periodicity.", cab.infos.get(0));
    }

    /* -------------------------------------------------------------
     * periodBarriersCrossed()
     * ------------------------------------------------------------- */
    @Test
    public void testPeriodBarriersCrossed_Hour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        long start = 0L;
        long end = 3 * CoreConstants.MILLIS_IN_ONE_HOUR; // three hours later
        assertEquals(3L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void testPeriodBarriersCrossed_Day() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        long start = 0L;
        long end = 5 * CoreConstants.MILLIS_IN_ONE_DAY; // five days later
        assertEquals(5L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void testPeriodBarriersCrossed_Month() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        Calendar cal = Calendar.getInstance();
        cal.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();

        cal.set(2020, Calendar.MARCH, 10, 0, 0, 0);
        long end = cal.getTimeInMillis();

        // Jan -> Mar = 2 months
        assertEquals(2L, rc.periodBarriersCrossed(start, end));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPeriodBarriersCrossed_StartAfterEnd() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        rc.periodBarriersCrossed(1000L, 0L);
    }

    /* -------------------------------------------------------------
     * diffInMonths()
     * ------------------------------------------------------------- */
    @Test
    public void testDiffInMonths_Simple() {
        Calendar startCal = Calendar.getInstance();
        startCal.set(2019, Calendar.DECEMBER, 31, 0, 0, 0);
        startCal.set(Calendar.MILLISECOND, 0);
        Calendar endCal = Calendar.getInstance();
        endCal.set(2020, Calendar.FEBRUARY, 1, 0, 0, 0);
        endCal.set(Calendar.MILLISECOND, 0);
        long diff = RollingCalendar.diffInMonths(startCal.getTimeInMillis(), endCal.getTimeInMillis());
        assertEquals(2, diff);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDiffInMonths_StartAfterEnd() {
        Calendar startCal = Calendar.getInstance();
        startCal.set(2021, Calendar.JANUARY, 1, 0, 0, 0);
        Calendar endCal = Calendar.getInstance();
        endCal.set(2020, Calendar.JANUARY, 1, 0, 0, 0);
        RollingCalendar.diffInMonths(startCal.getTimeInMillis(), endCal.getTimeInMillis());
    }

    /* -------------------------------------------------------------
     * getStartOfCurrentPeriodWithGMTOffsetCorrection()
     * ------------------------------------------------------------- */
    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_Utc() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        long now = 30 * CoreConstants.MILLIS_IN_ONE_MINUTE; // 00:30 of epoch hour
        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, TimeZone.getTimeZone("UTC"));
        assertEquals(0L, start);
    }

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_WithOffset() {
        // Use a timezone with a fixed offset (e.g., GMT+02:00)
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        long now = 0L; // epoch (00:00 UTC) which is 02:00 in the chosen zone
        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);
        // The start of the current hour in UTC, corrected for the +02:00 offset,
        // should be -2 hours (i.e., -7200000 ms)
        assertEquals(-2 * CoreConstants.MILLIS_IN_ONE_HOUR, start);
    }

    /* -------------------------------------------------------------
     * getEndOfNextNthPeriod() and getNextTriggeringDate()
     * ------------------------------------------------------------- */
    @Test
    public void testGetEndOfNextNthPeriod_Day() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        Instant now = Instant.ofEpochMilli(1 * CoreConstants.MILLIS_IN_ONE_HOUR); // 01:00 on epoch day
        Instant next = rc.getEndOfNextNthPeriod(now, 1);
        // Next day start = epoch + 24h
        assertEquals(Instant.ofEpochMilli(CoreConstants.MILLIS_IN_ONE_DAY), next);
    }

    @Test
    public void testGetNextTriggeringDate_Hour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        Instant now = Instant.ofEpochMilli(45 * CoreConstants.MILLIS_IN_ONE_MINUTE); // 00:45
        Instant next = rc.getNextTriggeringDate(now);
        // top of next hour = 01:00 (= 3600000 ms)
        assertEquals(Instant.ofEpochMilli(CoreConstants.MILLIS_IN_ONE_HOUR), next);
    }

    /* -------------------------------------------------------------
     * innerGetEndOfThisPeriod / innerGetEndOfNextNthPeriod
     * (indirectly via public wrappers)
     * ------------------------------------------------------------- */
    @Test
    public void testInnerGetEndOfThisPeriod_TopOfMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm");
        Instant now = Instant.ofEpochMilli(12_345L); // arbitrary instant
        // Request the end of *this* minute (i.e. next minute start)
        Instant endOfMinute = RollingCalendar.innerGetEndOfThisPeriod(
                new GregorianCalendar(TimeZone.getTimeZone("UTC"), Locale.getDefault()),
                PeriodicityType.TOP_OF_MINUTE,
                now);
        // The returned instant must be aligned to the next minute boundary.
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(endOfMinute.toEpochMilli());
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testInnerGetEndOfNextNthPeriod_TopOfWeek() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        // Choose a Wednesday (1970-01-01 is a Thursday, so we pick 1970-01-07)
        Instant wednesday = Instant.ofEpochMilli(6 * CoreConstants.MILLIS_IN_ONE_DAY);
        Instant nextWeek = RollingCalendar.innerGetEndOfNextNthPeriod(
                new GregorianCalendar(TimeZone.getTimeZone("UTC"), Locale.getDefault()),
                PeriodicityType.TOP_OF_WEEK,
                wednesday,
                1);
        // One week later = +7 days
        assertEquals(wednesday.plusMillis(7 * CoreConstants.MILLIS_IN_ONE_DAY), nextWeek);
    }
}
