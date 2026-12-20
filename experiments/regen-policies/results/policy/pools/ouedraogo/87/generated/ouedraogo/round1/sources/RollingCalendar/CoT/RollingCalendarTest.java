package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RollingCalendarTest {

    /* --------------------------------------------------------------------- */
    /* 1.  getPeriodicityType() & computePeriodicityType() basic checks       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetPeriodicityType_MillisecondGranularity() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss.SSS");
        assertEquals(PeriodicityType.TOP_OF_MILLISECOND, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_WithNullPattern_ReturnsErroneous() {
        RollingCalendar rc = new RollingCalendar((String) null);
        // the constructor already called computePeriodicityType()
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType());
        // calling it explicitly should give the same result
        assertEquals(PeriodicityType.ERRONEOUS, rc.computePeriodicityType());
    }

    /* --------------------------------------------------------------------- */
    /* 2.  isCollisionFree() edge cases                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsCollisionFree_TopOfHour_NoCollision() {
        // pattern includes hour, so periodicity is TOP_OF_HOUR
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType());
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_TopOfDay_CollisionDetected() {
        // pattern only day of month – collisions after 31 days
        RollingCalendar rc = new RollingCalendar("dd");
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType());
        assertFalse(rc.isCollisionFree());
    }

    /* --------------------------------------------------------------------- */
    /* 3.  printPeriodicity() – verify correct message is logged            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPrintPeriodicity_TopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        ContextAwareBase mockCab = mock(ContextAwareBase.class);

        rc.printPeriodicity(mockCab);

        verify(mockCab).addInfo("Roll-over at the top of every hour.");
    }

    /* --------------------------------------------------------------------- */
    /* 4.  periodBarriersCrossed() normal and exceptional scenarios          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPeriodBarriersCrossed_TopOfSecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss");
        long start = 0L;                              // 1970‑01‑01 00:00:00.000 UTC
        long end   = 5_000L;                          // +5 seconds
        long barriers = rc.periodBarriersCrossed(start, end);
        assertEquals(5L, barriers);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPeriodBarriersCrossed_StartAfterEnd_Throws() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss");
        rc.periodBarriersCrossed(10_000L, 5_000L);
    }

    /* --------------------------------------------------------------------- */
    /* 5.  diffInMonths() normal and exceptional cases                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDiffInMonths_NormalCase() {
        Calendar startCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        startCal.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        startCal.set(Calendar.MILLISECOND, 0);
        long start = startCal.getTimeInMillis();

        Calendar endCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        endCal.set(2021, Calendar.APRIL, 10, 0, 0, 0);
        endCal.set(Calendar.MILLISECOND, 0);
        long end = endCal.getTimeInMillis();

        // Jan 2020 -> Apr 2021 = 1 year (12 months) + 3 months = 15
        assertEquals(15, RollingCalendar.diffInMonths(start, end));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDiffInMonths_StartAfterEnd_Throws() {
        RollingCalendar.diffInMonths(2_000L, 1_000L);
    }

    /* --------------------------------------------------------------------- */
    /* 6.  getEndOfNextNthPeriod() and getNextTriggeringDate()                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetEndOfNextNthPeriod_TopOfMinute_TwoPeriodsAhead() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm");
        // instant = 1970‑01‑01 00:00:30.000
        Instant instant = Instant.ofEpochMilli(30_000L);
        Instant expected = Instant.ofEpochMilli(2 * CoreConstants.MILLIS_IN_ONE_MINUTE);
        Instant result = rc.getEndOfNextNthPeriod(instant, 2);
        assertEquals(expected, result);
    }

    @Test
    public void testGetNextTriggeringDate_TopOfMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm");
        Instant instant = Instant.ofEpochMilli(45_000L); // 45 seconds
        // next triggering date should be start of next minute = 00:01:00.000
        Instant expected = Instant.ofEpochMilli(CoreConstants.MILLIS_IN_ONE_MINUTE);
        assertEquals(expected, rc.getNextTriggeringDate(instant));
    }

    /* --------------------------------------------------------------------- */
    /* 7.  getStartOfCurrentPeriodWithGMTOffsetCorrection()                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_UTC() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss");
        long corrected = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(0L, TimeZone.getTimeZone("UTC"));
        assertEquals(0L, corrected);
    }

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_WithOffset() {
        // Use a timezone with a +05:00 offset
        TimeZone tz = TimeZone.getTimeZone("GMT+05:00");
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH", tz, Locale.US);
        // For epoch (00:00 UTC) the "top of hour" instant is still 0.
        // The method adds the zone offset (+5h) -> 5 * 60 * 60 * 1000 ms
        long expected = 5L * 60L * 60L * 1000L;
        long corrected = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(0L, tz);
        assertEquals(expected, corrected);
    }

    /* --------------------------------------------------------------------- */
    /* 8.  Constructors – ensure they initialise correctly                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructor_WithTimeZoneAndLocale() {
        TimeZone tz = TimeZone.getTimeZone("GMT-03:00");
        Locale locale = Locale.FRANCE;
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", tz, locale);
        assertEquals(tz, rc.getTimeZone());
        assertEquals(locale, rc.getLocale());
        // Pattern "yyyy-MM-dd" yields TOP_OF_DAY
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType());
    }
}
