package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RollingCalendarTest {

    /* --------------------------------------------------------------------- */
    /* Helper utilities                                                    */
    /* --------------------------------------------------------------------- */

    /** Parses a date‑time string in UTC using the supplied pattern. */
    private static long utcMillis(String pattern, String dateTime) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.parse(dateTime).getTime();
    }

    /** Simple concrete ContextAwareBase that records messages passed to addInfo(). */
    private static class RecordingContextAware extends ContextAwareBase {
        private final List<String> infos = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
            super.addInfo(msg);
        }

        List<String> getInfos() {
            return infos;
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Constructor & computePeriodicityType                               */
    /* --------------------------------------------------------------------- */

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
    public void testComputePeriodicityType_ErroneousWhenPatternIsNull() {
        RollingCalendar rc = new RollingCalendar(null);
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType());
    }

    @Test
    public void testConstructor_WithTimeZoneAndLocale() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Locale locale = Locale.US;
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH", tz, locale);
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType());
        assertEquals(tz, rc.getTimeZone());
        assertEquals(locale, rc.getLocale());
    }

    /* --------------------------------------------------------------------- */
    /* 2. isCollisionFree                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsCollisionFree_TopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_TopOfDay() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_TopOfWeek() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_ErroneousReturnsTrueByDefault() {
        RollingCalendar rc = new RollingCalendar(null);
        assertTrue(rc.isCollisionFree()); // default branch returns true
    }

    /* --------------------------------------------------------------------- */
    /* 3. printPeriodicity                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPrintPeriodicity_TopOfMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm");
        RecordingContextAware cab = new RecordingContextAware();
        rc.printPeriodicity(cab);
        assertThat(cab.getInfos(), hasItem("Roll-over every minute."));
    }

    @Test
    public void testPrintPeriodicity_TopOfMonth() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        RecordingContextAware cab = new RecordingContextAware();
        rc.printPeriodicity(cab);
        assertThat(cab.getInfos(), hasItem("Rollover at start of every month."));
    }

    @Test
    public void testPrintPeriodicity_Erroneous() {
        RollingCalendar rc = new RollingCalendar(null);
        RecordingContextAware cab = new RecordingContextAware();
        rc.printPeriodicity(cab);
        assertThat(cab.getInfos(), hasItem("Unknown periodicity."));
    }

    /* --------------------------------------------------------------------- */
    /* 4. periodBarriersCrossed                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPeriodBarriersCrossed_Hour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        long start = utcMillis("yyyy-MM-dd-HH-mm-ss", "2022-01-01-10-15-00");
        long end   = utcMillis("yyyy-MM-dd-HH-mm-ss", "2022-01-01-13-45-00");
        // 3 whole hour boundaries crossed (10→11, 11→12, 12→13)
        assertEquals(3L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void testPeriodBarriersCrossed_Day() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        long start = utcMillis("yyyy-MM-dd-HH-mm-ss", "2022-01-01-23-59-59");
        long end   = utcMillis("yyyy-MM-dd-HH-mm-ss", "2022-01-04-00-00-01");
        // Crosses 3 day boundaries (1→2,2→3,3→4)
        assertEquals(3L, rc.periodBarriersCrossed(start, end));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPeriodBarriersCrossed_StartAfterEnd() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        rc.periodBarriersCrossed(2000L, 1000L);
    }

    @Test(expected = IllegalStateException.class)
    public void testPeriodBarriersCrossed_UnknownPeriodicity() {
        // Force an unknown periodicity by using a pattern that yields ERRONEOUS
        RollingCalendar rc = new RollingCalendar(null);
        rc.periodBarriersCrossed(0L, 1000L);
    }

    /* --------------------------------------------------------------------- */
    /* 5. diffInMonths                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDiffInMonths_SameMonth() {
        long start = utcMillis("yyyy-MM-dd", "2022-03-05");
        long end   = utcMillis("yyyy-MM-dd", "2022-03-28");
        assertEquals(0, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    public void testDiffInMonths_CrossTwoMonths() {
        long start = utcMillis("yyyy-MM-dd", "2022-01-15");
        long end   = utcMillis("yyyy-MM-dd", "2022-03-10");
        assertEquals(2, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    public void testDiffInMonths_CrossYearBoundary() {
        long start = utcMillis("yyyy-MM-dd", "2021-11-30");
        long end   = utcMillis("yyyy-MM-dd", "2022-02-01");
        assertEquals(3, RollingCalendar.diffInMonths(start, end));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDiffInMonths_StartAfterEnd() {
        long start = utcMillis("yyyy-MM-dd", "2022-04-01");
        long end   = utcMillis("yyyy-MM-dd", "2022-03-01");
        RollingCalendar.diffInMonths(start, end);
    }

    /* --------------------------------------------------------------------- */
    /* 6. getEndOfNextNthPeriod / getNextTriggeringDate                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetEndOfNextNthPeriod_TopOfMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm");
        Instant instant = Instant.ofEpochMilli(utcMillis("yyyy-MM-dd-HH-mm-ss", "2022-05-01-12-34-45"));
        Instant expected = Instant.ofEpochMilli(utcMillis("yyyy-MM-dd-HH-mm-ss", "2022-05-01-12-35-00"));
        assertEquals(expected, rc.getEndOfNextNthPeriod(instant, 1));
    }

    @Test
    public void testGetNextTriggeringDate_TopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        Instant instant = Instant.ofEpochMilli(utcMillis("yyyy-MM-dd-HH-mm-ss", "2022-05-01-12-15-30"));
        Instant expected = Instant.ofEpochMilli(utcMillis("yyyy-MM-dd-HH-mm-ss", "2022-05-01-13-00-00"));
        assertEquals(expected, rc.getNextTriggeringDate(instant));
    }

    /* --------------------------------------------------------------------- */
    /* 7. getStartOfCurrentPeriodWithGMTOffsetCorrection                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_TopOfHour_UTC() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        // 2022‑03‑15 10:27:45 UTC
        long now = utcMillis("yyyy-MM-dd-HH-mm-ss", "2022-03-15-10-27-45");
        long startOfPeriod = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, TimeZone.getTimeZone("UTC"));
        long expected = utcMillis("yyyy-MM-dd-HH-mm-ss", "2022-03-15-10-00-00");
        assertEquals(expected, startOfPeriod);
    }

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_TopOfDay_WithDST() {
        // Use America/New_York where DST starts on 2022‑03‑13 at 02:00 local time.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // 2022‑03‑13 01:30 EST (UTC‑05:00) => epoch millis
        long now = utcMillis("yyyy-MM-dd-HH-mm", "2022-03-13-06-30"); // 01:30 EST = 06:30 UTC
        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now,
                TimeZone.getTimeZone("America/New_York"));
        // The start of the day in New York on that date is 2022‑03‑13 00:00 EST (UTC‑05:00)
        long expected = utcMillis("yyyy-MM-dd-HH-mm", "2022-03-13-05-00");
        assertEquals(expected, start);
    }

    /* --------------------------------------------------------------------- */
    /* 8. Edge case: null datePattern handling                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNullDatePatternDoesNotThrowInPublicMethods() {
        RollingCalendar rc = new RollingCalendar(null);
        // All public methods that do not depend on a concrete pattern should behave gracefully.
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType());
        assertTrue(rc.isCollisionFree());
        RecordingContextAware cab = new RecordingContextAware();
        rc.printPeriodicity(cab);
        assertThat(cab.getInfos(), hasItem("Unknown periodicity."));
        // periodBarriersCrossed should throw because periodicity is ERRONEOUS (unknown)
        try {
            rc.periodBarriersCrossed(0L, 1000L);
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            // expected
        }
    }
}
