package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.helper.PeriodicityType;
import org.junit.Test;

import java.time.Instant;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RollingCalendarTest {

    /* --------------------------------------------------------------------- *
     * Helper classes
     * --------------------------------------------------------------------- */

    /** Simple ContextAwareBase that records the messages passed to addInfo(). */
    private static class RecordingContext extends ContextAwareBase {
        private final List<String> infos = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        public List<String> getInfos() {
            return infos;
        }
    }

    /** Utility to create a GregorianCalendar at UTC for the epoch (1970‑01‑01T00:00:00Z). */
    private static Calendar utcEpochCalendar() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(0L);
        return cal;
    }

    /* --------------------------------------------------------------------- *
     * Tests for computePeriodicityType() via the public constructors
     * --------------------------------------------------------------------- */

    @Test
    public void testComputePeriodicityType_Millisecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd HH:mm:ss.SSS");
        assertEquals(PeriodicityType.TOP_OF_MILLISECOND, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Second() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd HH:mm:ss");
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Minute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd HH:mm");
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Hour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd HH");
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
    public void testComputePeriodicityType_Erroneous() {
        RollingCalendar rc = new RollingCalendar(null);
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType());
    }

    /* --------------------------------------------------------------------- *
     * Tests for isCollisionFree()
     * --------------------------------------------------------------------- */

    @Test
    public void testIsCollisionFree_TopOfHour_NoCollision() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd HH");
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_TopOfDay_WithCollision() {
        // Pattern containing only the year -> all days within the same year collide.
        RollingCalendar rc = new RollingCalendar("yyyy");
        assertFalse(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_TopOfWeek_NoCollision() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        assertTrue(rc.isCollisionFree());
    }

    /* --------------------------------------------------------------------- *
     * Tests for printPeriodicity()
     * --------------------------------------------------------------------- */

    @Test
    public void testPrintPeriodicity_Messages() {
        RecordingContext ctx = new RecordingContext();

        // Test a few different periodicities
        RollingCalendar rcSecond = new RollingCalendar("yyyy-MM-dd HH:mm:ss");
        rcSecond.printPeriodicity(ctx);
        assertThat(ctx.getInfos(), hasItem("Roll-over every second."));

        ctx.getInfos().clear();
        RollingCalendar rcHour = new RollingCalendar("yyyy-MM-dd HH");
        rcHour.printPeriodicity(ctx);
        assertThat(ctx.getInfos(), hasItem("Roll-over at the top of every hour."));

        ctx.getInfos().clear();
        RollingCalendar rcMonth = new RollingCalendar("yyyy-MM");
        rcMonth.printPeriodicity(ctx);
        assertThat(ctx.getInfos(), hasItem("Rollover at start of every month."));
    }

    /* --------------------------------------------------------------------- *
     * Tests for periodBarriersCrossed()
     * --------------------------------------------------------------------- */

    @Test
    public void testPeriodBarriersCrossed_TopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd HH");
        // start = 00:30, end = 02:30 (both UTC)
        long start = 30L * CoreConstants.MILLIS_IN_ONE_MINUTE;
        long end = (2L * 60 + 30L) * CoreConstants.MILLIS_IN_ONE_MINUTE;
        long barriers = rc.periodBarriersCrossed(start, end);
        assertEquals(2L, barriers); // crossed hour 0→1 and 1→2
    }

    @Test
    public void testPeriodBarriersCrossed_TopOfDay() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // start = Jan 01 12:00, end = Jan 04 12:00
        long start = 12L * CoreConstants.MILLIS_IN_ONE_HOUR;
        long end = (3L * 24 + 12L) * CoreConstants.MILLIS_IN_ONE_HOUR;
        assertEquals(3L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void testPeriodBarriersCrossed_TopOfMonth() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();

        cal.set(2021, Calendar.MARCH, 10, 0, 0, 0);
        long end = cal.getTimeInMillis();

        // Jan 2020 → Mar 2021 = 14 months
        assertEquals(14L, rc.periodBarriersCrossed(start, end));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPeriodBarriersCrossed_StartAfterEnd() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        rc.periodBarriersCrossed(1000L, 500L);
    }

    /* --------------------------------------------------------------------- *
     * Tests for diffInMonths()
     * --------------------------------------------------------------------- */

    @Test
    public void testDiffInMonths_Simple() {
        Calendar start = Calendar.getInstance();
        start.set(2020, Calendar.MARCH, 15, 0, 0, 0);
        start.set(Calendar.MILLISECOND, 0);
        Calendar end = Calendar.getInstance();
        end.set(2021, Calendar.JUNE, 10, 0, 0, 0);
        end.set(Calendar.MILLISECOND, 0);
        long diff = RollingCalendar.diffInMonths(start.getTimeInMillis(), end.getTimeInMillis());
        // (2021-2020)*12 + (June - March) = 12 + 3 = 15
        assertEquals(15, diff);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDiffInMonths_StartAfterEnd() {
        Calendar start = Calendar.getInstance();
        start.set(2022, Calendar.JANUARY, 1, 0, 0, 0);
        Calendar end = Calendar.getInstance();
        end.set(2021, Calendar.JANUARY, 1, 0, 0, 0);
        RollingCalendar.diffInMonths(start.getTimeInMillis(), end.getTimeInMillis());
    }

    /* --------------------------------------------------------------------- *
     * Tests for getEndOfNextNthPeriod() and getNextTriggeringDate()
     * --------------------------------------------------------------------- */

    @Test
    public void testGetNextTriggeringDate_TopOfMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd HH:mm");
        Instant now = Instant.ofEpochMilli(0L); // epoch
        Instant next = rc.getNextTriggeringDate(now);
        // The next minute after epoch is 00:01:00
        assertEquals(Instant.ofEpochMilli(CoreConstants.MILLIS_IN_ONE_MINUTE), next);
    }

    @Test
    public void testGetEndOfNextNthPeriod_TopOfWeek() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        // epoch = 1970‑01‑01 (Thursday). The first week according to default locale starts on Sunday.
        Instant nextWeek = rc.getEndOfNextNthPeriod(Instant.ofEpochMilli(0L), 1);
        // Compute expected: start of week (Sunday) + 1 week
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("GMT"));
        cal.setTimeInMillis(0L);
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.WEEK_OF_YEAR, 1);
        assertEquals(Instant.ofEpochMilli(cal.getTimeInMillis()), nextWeek);
    }

    /* --------------------------------------------------------------------- *
     * Tests for getStartOfCurrentPeriodWithGMTOffsetCorrection()
     * --------------------------------------------------------------------- */

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_Gmt() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd HH");
        // 30 minutes after epoch, GMT timezone
        long now = 30L * CoreConstants.MILLIS_IN_ONE_MINUTE;
        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, TimeZone.getTimeZone("GMT"));
        // Should be floored to the top of the hour (epoch)
        assertEquals(0L, start);
    }

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_WithOffset() {
        // Use a timezone with a fixed offset (+02:00) that does not have DST.
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd HH", tz, Locale.US);
        // Instant representing 2021‑01‑01T01:30:00+02:00 => epoch millis = (2021‑01‑01T00:30Z)
        Calendar cal = Calendar.getInstance(tz);
        cal.set(2021, Calendar.JANUARY, 1, 1, 30, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long now = cal.getTimeInMillis();

        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);
        // The start of the current hour in the same timezone is 2021‑01‑01T01:00+02:00
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long expected = cal.getTimeInMillis();
        assertEquals(expected, start);
    }

    /* --------------------------------------------------------------------- *
     * Additional sanity checks
     * --------------------------------------------------------------------- */

    @Test
    public void testConstructor_WithTimeZoneAndLocale() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Locale locale = Locale.CANADA_FRENCH;
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd HH:mm:ss", tz, locale);
        assertNotNull(rc);
        // Verify that the calendar's timezone matches the one supplied
        assertEquals(tz, rc.getTimeZone());
        // The periodicity type should be SECOND for the given pattern
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType());
    }
}
