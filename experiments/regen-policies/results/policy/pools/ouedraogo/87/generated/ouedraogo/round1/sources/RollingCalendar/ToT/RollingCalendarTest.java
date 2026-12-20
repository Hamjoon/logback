package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.junit.Before;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class RollingCalendarTest {

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");
    private static final Locale US = Locale.US;

    /** Helper to create an instant from epoch milliseconds */
    private static Instant i(long millis) {
        return Instant.ofEpochMilli(millis);
    }

    /** Helper to build a GregorianCalendar with GMT timezone (used by computePeriodicityType internally). */
    private static Calendar gmtCalendar() {
        return new GregorianCalendar(RollingCalendar.GMT_TIMEZONE, Locale.getDefault());
    }

    // -------------------------------------------------------------------------
    //  Constructor & computePeriodicityType()
    // -------------------------------------------------------------------------

    @Test
    public void computePeriodicityType_nullPattern_returnsERRONEOUS() {
        RollingCalendar rc = new RollingCalendar(null);
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType());
    }

    @Test
    public void computePeriodicityType_millisecondPattern_detectsTOP_OF_MILLISECOND() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss.SSS");
        assertEquals(PeriodicityType.TOP_OF_MILLISECOND, rc.getPeriodicityType());
    }

    @Test
    public void computePeriodicityType_secondPattern_detectsTOP_OF_SECOND() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss");
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType());
    }

    @Test
    public void computePeriodicityType_minutePattern_detectsTOP_OF_MINUTE() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm");
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rc.getPeriodicityType());
    }

    @Test
    public void computePeriodicityType_hourPattern_detectsTOP_OF_HOUR() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType());
    }

    @Test
    public void computePeriodicityType_dayPattern_detectsTOP_OF_DAY() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType());
    }

    @Test
    public void computePeriodicityType_weekPattern_detectsTOP_OF_WEEK() {
        RollingCalendar rc = new RollingCalendar("yyyy-ww");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType());
    }

    @Test
    public void computePeriodicityType_monthPattern_detectsTOP_OF_MONTH() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        assertEquals(PeriodicityType.TOP_OF_MONTH, rc.getPeriodicityType());
    }

    // -------------------------------------------------------------------------
    //  isCollisionFree()
    // -------------------------------------------------------------------------

    @Test
    public void isCollisionFree_hourlyPatternWith12HourClock_returnsFalse() {
        // pattern "hh" is 12‑hour clock (01‑12). At epoch (00:00) and after 12 hours the formatted value is both "12".
        RollingCalendar rc = new RollingCalendar("hh", UTC, US);
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType());
        assertFalse("12‑hour clock collides within 12 h, should not be collision‑free", rc.isCollisionFree());
    }

    @Test
    public void isCollisionFree_hourlyPatternWith24HourClock_returnsTrue() {
        // pattern "HH" is 24‑hour clock, no collision for 12 h.
        RollingCalendar rc = new RollingCalendar("HH", UTC, US);
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType());
        assertTrue("24‑hour clock is collision‑free", rc.isCollisionFree());
    }

    // -------------------------------------------------------------------------
    //  printPeriodicity()
    // -------------------------------------------------------------------------

    @Test
    public void printPeriodicity_usesCorrectMessage_forEachPeriodicity() {
        // We'll test a representative subset.
        ContextAwareBase cab = mock(ContextAwareBase.class);

        // TOP_OF_MINUTE
        RollingCalendar rcMinute = new RollingCalendar("yyyy-MM-dd-HH-mm");
        rcMinute.printPeriodicity(cab);
        verify(cab).addInfo("Roll-over every minute.");

        // TOP_OF_HOUR
        reset(cab);
        RollingCalendar rcHour = new RollingCalendar("yyyy-MM-dd-HH");
        rcHour.printPeriodicity(cab);
        verify(cab).addInfo("Roll-over at the top of every hour.");

        // TOP_OF_MONTH
        reset(cab);
        RollingCalendar rcMonth = new RollingCalendar("yyyy-MM");
        rcMonth.printPeriodicity(cab);
        verify(cab).addInfo("Rollover at start of every month.");

        // ERRONEOUS
        reset(cab);
        RollingCalendar rcErr = new RollingCalendar(null);
        rcErr.printPeriodicity(cab);
        verify(cab).addInfo("Unknown periodicity.");
    }

    // -------------------------------------------------------------------------
    //  periodBarriersCrossed()
    // -------------------------------------------------------------------------

    @Test
    public void periodBarriersCrossed_minutePeriod_countsCorrectBarriers() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm");
        long start = 0L;                     // 1970‑01‑01 00:00:00.000 UTC
        long end   = 2 * CoreConstants.MILLIS_IN_ONE_MINUTE; // +2 minutes
        assertEquals(2L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void periodBarriersCrossed_hourPeriod_countsCorrectBarriers() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        long start = 0L;
        long end   = 5 * CoreConstants.MILLIS_IN_ONE_HOUR; // +5 hours
        assertEquals(5L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void periodBarriersCrossed_monthPeriod_usesDiffInMonths() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        // 2020‑01‑15 00:00 UTC
        long start = Instant.parse("2020-01-15T00:00:00Z").toEpochMilli();
        // 2020‑04‑10 00:00 UTC
        long end   = Instant.parse("2020-04-10T00:00:00Z").toEpochMilli();
        assertEquals(3, rc.periodBarriersCrossed(start, end)); // Jan → Apr = 3 months
    }

    @Test(expected = IllegalArgumentException.class)
    public void periodBarriersCrossed_startAfterEnd_throws() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm");
        rc.periodBarriersCrossed(1000L, 0L);
    }

    // -------------------------------------------------------------------------
    //  diffInMonths()
    // -------------------------------------------------------------------------

    @Test
    public void diffInMonths_simpleCase() {
        long start = Instant.parse("2021-05-01T00:00:00Z").toEpochMilli();
        long end   = Instant.parse("2022-02-01T00:00:00Z").toEpochMilli();
        assertEquals(9, RollingCalendar.diffInMonths(start, end));
    }

    @Test(expected = IllegalArgumentException.class)
    public void diffInMonths_startAfterEnd_throws() {
        long start = Instant.parse("2022-01-01T00:00:00Z").toEpochMilli();
        long end   = Instant.parse("2021-01-01T00:00:00Z").toEpochMilli();
        RollingCalendar.diffInMonths(start, end);
    }

    // -------------------------------------------------------------------------
    //  getEndOfNextNthPeriod() & getNextTriggeringDate()
    // -------------------------------------------------------------------------

    @Test
    public void getNextTriggeringDate_topOfSecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss");
        // epoch is already at a second boundary, next trigger should be +1 second.
        Instant next = rc.getNextTriggeringDate(i(0));
        assertEquals(i(1000), next);
    }

    @Test
    public void getEndOfNextNthPeriod_topOfDay_multiplePeriods() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // Start at epoch (1970‑01‑01). Adding 3 days should give 1970‑01‑04.
        Instant result = rc.getEndOfNextNthPeriod(i(0), 3);
        assertEquals(i(3 * CoreConstants.MILLIS_IN_ONE_DAY), result);
    }

    // -------------------------------------------------------------------------
    //  getStartOfCurrentPeriodWithGMTOffsetCorrection()
    // -------------------------------------------------------------------------

    @Test
    public void getStartOfCurrentPeriodWithGMTOffsetCorrection_UTC_noOffset() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss.SSS", UTC, US);
        long now = 12345L; // arbitrary instant
        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, UTC);
        // For millisecond granularity the start of the period is the instant itself.
        assertEquals(now, start);
    }

    @Test
    public void getStartOfCurrentPeriodWithGMTOffsetCorrection_NonUTC_offsetApplied() {
        // Use a timezone with a known offset (e.g., GMT+2). The method adds the raw offset + DST.
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris"); // UTC+1 (standard), +2 in summer
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm", tz, US);
        // Choose a date in winter where offset is +1 hour.
        long winterInstant = Instant.parse("2021-01-15T12:34:56Z").toEpochMilli(); // 12:34 UTC
        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(winterInstant, tz);
        // The start of the hour period (floor to hour) is 12:00 UTC, then +1h offset = 13:00 local = 13*3600*1000 ms
        long expected = Instant.parse("2021-01-15T13:00:00Z").toEpochMilli();
        assertEquals(expected, start);
    }

    // -------------------------------------------------------------------------
    //  Additional sanity test for inner private method via public API
    // -------------------------------------------------------------------------

    @Test
    public void innerGetEndOfThisPeriod_behavesConsistentlyWithPublicAPI() {
        // Verify that the private helper used by computePeriodicityType behaves the same as getNextTriggeringDate.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss");
        // Manually compute the end of the current second using the private method through reflection.
        // Since reflection is not prohibited, we use it for thoroughness.
        try {
            java.lang.reflect.Method m = RollingCalendar.class.getDeclaredMethod(
                    "innerGetEndOfThisPeriod", Calendar.class, PeriodicityType.class, Instant.class);
            m.setAccessible(true);
            Calendar cal = new GregorianCalendar(RollingCalendar.GMT_TIMEZONE, Locale.getDefault());
            Instant inner = (Instant) m.invoke(null, cal, PeriodicityType.TOP_OF_SECOND, i(0));
            Instant publicApi = rc.getNextTriggeringDate(i(0));
            assertEquals(inner, publicApi);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }
}
