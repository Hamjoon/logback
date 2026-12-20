package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendarTest {

    /* ----------------------------------------------------------------------
     * Helper class used to capture messages sent to ContextAwareBase.addInfo(...)
     * ---------------------------------------------------------------------- */
    private static class CapturingContextAwareBase extends ContextAwareBase {
        private final List<String> infos = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        public List<String> getInfos() {
            return infos;
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Constructor + getPeriodicityType()
     * ---------------------------------------------------------------------- */
    @Test
    public void testConstructorAndGetPeriodicityType_TopOfDay() {
        // pattern that resolves to TOP_OF_DAY (date without time part)
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType());
    }

    @Test
    public void testConstructorWithTimeZoneAndLocale() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        Locale locale = Locale.US;
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH", tz, locale);
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType());
        assertEquals(tz, rc.getTimeZone());
        assertEquals(locale, rc.getLocale());
    }

    /* ----------------------------------------------------------------------
     * 2. computePeriodicityType()
     * ---------------------------------------------------------------------- */
    @Test
    public void testComputePeriodicityType_NullPatternReturnsErroneous() {
        RollingCalendar rc = new RollingCalendar(null);
        // computePeriodicityType is called from the constructor, but we call it again to be explicit
        PeriodicityType pt = rc.computePeriodicityType();
        assertEquals(PeriodicityType.ERRONEOUS, pt);
    }

    @Test
    public void testComputePeriodicityType_TopOfMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm");
        // The constructor already computed the type; we just verify it matches expectation
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rc.getPeriodicityType());
    }

    /* ----------------------------------------------------------------------
     * 3. isCollisionFree()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsCollisionFree_NoCollision() {
        // Pattern with day resolution – should be collision‑free for the checks performed in the method
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_WithCollision() {
        // Very coarse pattern – year only – will cause collisions for the deltas used in the method
        RollingCalendar rc = new RollingCalendar("yyyy");
        assertFalse(rc.isCollisionFree());
    }

    /* ----------------------------------------------------------------------
     * 4. printPeriodicity()
     * ---------------------------------------------------------------------- */
    @Test
    public void testPrintPeriodicity_TopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        CapturingContextAwareBase cab = new CapturingContextAwareBase();
        rc.printPeriodicity(cab);
        assertEquals(1, cab.getInfos().size());
        assertEquals("Roll-over at the top of every hour.", cab.getInfos().get(0));
    }

    @Test
    public void testPrintPeriodicity_Unknown() {
        // Use a pattern that does not map to any known periodicity -> ERRONEOUS
        RollingCalendar rc = new RollingCalendar("invalid-pattern-@@@");
        CapturingContextAwareBase cab = new CapturingContextAwareBase();
        rc.printPeriodicity(cab);
        assertEquals(1, cab.getInfos().size());
        assertEquals("Unknown periodicity.", cab.getInfos().get(0));
    }

    /* ----------------------------------------------------------------------
     * 5. periodBarriersCrossed()
     * ---------------------------------------------------------------------- */
    @Test
    public void testPeriodBarriersCrossed_TopOfMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm");
        long start = 0L;                                   // epoch
        long end = 5 * CoreConstants.MILLIS_IN_ONE_MINUTE; // 5 minutes later
        long barriers = rc.periodBarriersCrossed(start, end);
        assertEquals(5L, barriers);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPeriodBarriersCrossed_StartAfterEnd() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        rc.periodBarriersCrossed(10_000L, 5_000L); // should throw
    }

    @Test
    public void testPeriodBarriersCrossed_TopOfMonth() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        // Jan 15 2020 to Apr 10 2020 -> 3 month boundaries crossed (Feb, Mar, Apr)
        Instant start = Instant.parse("2020-01-15T12:00:00Z");
        Instant end   = Instant.parse("2020-04-10T12:00:00Z");
        long barriers = rc.periodBarriersCrossed(start.toEpochMilli(), end.toEpochMilli());
        assertEquals(3L, barriers);
    }

    /* ----------------------------------------------------------------------
     * 6. diffInMonths()
     * ---------------------------------------------------------------------- */
    @Test
    public void testDiffInMonths_SameMonth() {
        long start = Instant.parse("2021-06-01T00:00:00Z").toEpochMilli();
        long end   = Instant.parse("2021-06-30T23:59:59Z").toEpochMilli();
        assertEquals(0, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    public void testDiffInMonths_MultipleMonths() {
        long start = Instant.parse("2020-01-15T00:00:00Z").toEpochMilli();
        long end   = Instant.parse("2021-04-01T00:00:00Z").toEpochMilli();
        // 1 year (12 months) + 3 months = 15 months
        assertEquals(15, RollingCalendar.diffInMonths(start, end));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDiffInMonths_StartAfterEnd() {
        long start = Instant.parse("2022-01-01T00:00:00Z").toEpochMilli();
        long end   = Instant.parse("2021-01-01T00:00:00Z").toEpochMilli();
        RollingCalendar.diffInMonths(start, end);
    }

    /* ----------------------------------------------------------------------
     * 7. getEndOfNextNthPeriod() & getNextTriggeringDate()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetEndOfNextNthPeriod_TopOfDay() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        Instant epoch = Instant.ofEpochMilli(0L);
        // next day start (midnight UTC) = 24 * 60 * 60 * 1000 ms
        Instant expected = Instant.ofEpochMilli(CoreConstants.MILLIS_IN_ONE_DAY);
        assertEquals(expected, rc.getEndOfNextNthPeriod(epoch, 1));
    }

    @Test
    public void testGetNextTriggeringDate_TopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        // 2021-03-14T10:23:45Z -> next hour start = 11:00:00
        Instant instant = Instant.parse("2021-03-14T10:23:45Z");
        Instant expected = Instant.parse("2021-03-14T11:00:00Z");
        assertEquals(expected, rc.getNextTriggeringDate(instant));
    }

    /* ----------------------------------------------------------------------
     * 8. getStartOfCurrentPeriodWithGMTOffsetCorrection()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_TopOfHour_Utc() {
        TimeZone utc = TimeZone.getTimeZone("UTC");
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH", utc, Locale.US);
        // 01:45 UTC -> start of current hour = 01:00 UTC (epoch + 1 hour)
        long now = Instant.parse("2021-07-01T01:45:00Z").toEpochMilli();
        long startOfPeriod = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, utc);
        long expected = Instant.parse("2021-07-01T01:00:00Z").toEpochMilli();
        assertEquals(expected, startOfPeriod);
    }

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_TopOfDay_WithOffset() {
        // Use a timezone with a fixed offset (e.g., GMT+02:00) to verify the correction logic
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", tz, Locale.US);
        // 2021-12-01T10:30:00+02:00 == 2021-12-01T08:30:00Z
        long now = Instant.parse("2021-12-01T08:30:00Z").toEpochMilli();
        long startOfPeriod = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);
        // Start of day in the given zone is 2021-12-01T00:00:00+02:00 == 2021-11-30T22:00:00Z
        long expected = Instant.parse("2021-11-30T22:00:00Z").toEpochMilli();
        assertEquals(expected, startOfPeriod);
    }

    /* ----------------------------------------------------------------------
     * 9. Edge case: very short pattern causing ERRONEOUS periodicity
     * ---------------------------------------------------------------------- */
    @Test
    public void testErroneousPeriodicityType() {
        // pattern that does not change with any of the known periods (e.g., constant string)
        RollingCalendar rc = new RollingCalendar("'constant'");
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType());
        // isCollisionFree should default to true for ERRONEOUS because the switch falls through
        assertTrue(rc.isCollisionFree());
    }
}
