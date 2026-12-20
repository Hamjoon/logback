package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RollingCalendarTest {

    /** Simple ContextAwareBase that records the messages passed to addInfo(). */
    private static class RecordingContextAware extends ContextAwareBase {
        private final List<String> infos = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        public List<String> getInfos() {
            return infos;
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  computePeriodicityType & getPeriodicityType                           */
    /* ---------------------------------------------------------------------- */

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
    public void testComputePeriodicityType_Erroneous() {
        RollingCalendar rc = new RollingCalendar(null);
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType());
    }

    /* ---------------------------------------------------------------------- */
    /*  isCollisionFree                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsCollisionFree_HourPattern() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        // No collision for hour pattern → should be true
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_DayPattern() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // Day pattern is also collision‑free (different day after 7,31,365 days)
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_CollidingPattern() {
        // Pattern that only contains the year – every delta will format to the same string,
        // therefore collisions are detected and the method returns false.
        RollingCalendar rc = new RollingCalendar("yyyy");
        // The computePeriodicityType will be ERRONEOUS, but the collision logic still works.
        assertFalse(rc.isCollisionFree());
    }

    /* ---------------------------------------------------------------------- */
    /*  printPeriodicity                                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPrintPeriodicity_OutputsCorrectMessage() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss");
        RecordingContextAware ctx = new RecordingContextAware();
        rc.printPeriodicity(ctx);
        assertThat(ctx.getInfos(), hasSize(1));
        assertThat(ctx.getInfos().get(0), containsString("Roll-over every second"));
    }

    @Test
    public void testPrintPeriodicity_UnknownPeriodicity() {
        RollingCalendar rc = new RollingCalendar(null);
        RecordingContextAware ctx = new RecordingContextAware();
        rc.printPeriodicity(ctx);
        assertThat(ctx.getInfos(), hasSize(1));
        assertThat(ctx.getInfos().get(0), containsString("Unknown periodicity"));
    }

    /* ---------------------------------------------------------------------- */
    /*  periodBarriersCrossed                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPeriodBarriersCrossed_Hour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        long start = 0L;                                   // 1970‑01‑01 00:00:00.000 UTC
        long end   = 3 * CoreConstants.MILLIS_IN_ONE_HOUR + 123; // 3 hours + 123 ms later
        long barriers = rc.periodBarriersCrossed(start, end);
        assertEquals(3L, barriers);
    }

    @Test
    public void testPeriodBarriersCrossed_Day() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        long start = 0L;
        long end   = 2 * CoreConstants.MILLIS_IN_ONE_DAY + 5000; // 2 days + 5 sec
        long barriers = rc.periodBarriersCrossed(start, end);
        assertEquals(2L, barriers);
    }

    @Test
    public void testPeriodBarriersCrossed_Month() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        // 2020‑01‑15 to 2020‑04‑10 → 3 month boundaries crossed (Jan→Feb, Feb→Mar, Mar→Apr)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();
        cal.set(2020, Calendar.APRIL, 10, 0, 0, 0);
        long end = cal.getTimeInMillis();
        long barriers = rc.periodBarriersCrossed(start, end);
        assertEquals(3L, barriers);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPeriodBarriersCrossed_StartAfterEnd() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        rc.periodBarriersCrossed(1000L, 500L);
    }

    /* ---------------------------------------------------------------------- */
    /*  diffInMonths                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDiffInMonths_Simple() {
        Calendar s = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        s.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        s.set(Calendar.MILLISECOND, 0);
        Calendar e = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        e.set(2021, Calendar.APRIL, 10, 0, 0, 0);
        e.set(Calendar.MILLISECOND, 0);
        int months = RollingCalendar.diffInMonths(s.getTimeInMillis(), e.getTimeInMillis());
        assertEquals(15, months);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDiffInMonths_StartAfterEnd() {
        Calendar s = Calendar.getInstance();
        s.set(2021, Calendar.JANUARY, 1);
        Calendar e = Calendar.getInstance();
        e.set(2020, Calendar.JANUARY, 1);
        RollingCalendar.diffInMonths(s.getTimeInMillis(), e.getTimeInMillis());
    }

    /* ---------------------------------------------------------------------- */
    /*  getEndOfNextNthPeriod / getNextTriggeringDate                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetEndOfNextNthPeriod_TopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        Instant now = Instant.ofEpochMilli(12345L); // 1970‑01‑01 00:00:12.345 UTC
        Instant next = rc.getEndOfNextNthPeriod(now, 1);
        // Should be the start of the next hour: 1970‑01‑01 01:00:00.000 UTC
        assertEquals(Instant.ofEpochMilli(CoreConstants.MILLIS_IN_ONE_HOUR), next);
    }

    @Test
    public void testGetNextTriggeringDate_TopOfDay() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        Instant now = Instant.ofEpochMilli(0L + 5 * CoreConstants.MILLIS_IN_ONE_HOUR);
        Instant next = rc.getNextTriggeringDate(now);
        // Next day start (1970‑01‑02 00:00:00.000 UTC)
        assertEquals(Instant.ofEpochMilli(CoreConstants.MILLIS_IN_ONE_DAY), next);
    }

    /* ---------------------------------------------------------------------- */
    /*  getStartOfCurrentPeriodWithGMTOffsetCorrection                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_Utc() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH", TimeZone.getTimeZone("UTC"), Locale.US);
        long arbitrary = 12345L; // 12.345 seconds after epoch
        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(arbitrary, TimeZone.getTimeZone("UTC"));
        // With hour periodicity the start should be floored to the hour (0)
        assertEquals(0L, start);
    }

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_WithDst() {
        // Use a zone that has DST – e.g. America/New_York.
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH", tz, Locale.US);

        // 2021‑03‑14 01:30:00 local time (just before the DST spring‑forward)
        Calendar cal = Calendar.getInstance(tz);
        cal.set(2021, Calendar.MARCH, 14, 1, 30, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long instant = cal.getTimeInMillis();

        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(instant, tz);

        // The start of the hour in that zone is 2021‑03‑14 01:00:00 local,
        // which in UTC is 2021‑03‑14 06:00:00 (because EST is UTC‑5 before DST)
        Calendar expected = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expected.set(2021, Calendar.MARCH, 14, 6, 0, 0);
        expected.set(Calendar.MILLISECOND, 0);
        assertEquals(expected.getTimeInMillis(), start);
    }

    /* ---------------------------------------------------------------------- */
    /*  Constructor with custom TimeZone / Locale                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructor_CustomTimeZoneAndLocale() {
        TimeZone tz = TimeZone.getTimeZone("GMT+2");
        Locale locale = Locale.FRANCE;
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", tz, locale);
        assertEquals(tz, rc.getTimeZone());
        assertEquals(locale, rc.getLocale());
        // Periodicity should still be TOP_OF_DAY
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType());
    }
}
