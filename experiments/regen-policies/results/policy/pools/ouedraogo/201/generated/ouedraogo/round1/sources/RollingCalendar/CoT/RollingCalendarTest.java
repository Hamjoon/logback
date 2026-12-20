package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendarTest {

    /* --------------------------------------------------------------------- */
    /* 1.  Public constructors and simple getters                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorWithPattern_setsPeriodicity() {
        // pattern that changes every millisecond
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss.SSS");
        assertNotNull(rc.getPeriodicityType());
        // The pattern includes milliseconds, the computed type must be TOP_OF_MILLISECOND
        assertEquals(PeriodicityType.TOP_OF_MILLISECOND, rc.getPeriodicityType());
    }

    @Test
    public void testConstructorWithPatternAndTZLocale() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Locale locale = Locale.US;
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm", tz, locale);
        assertNotNull(rc.getPeriodicityType());
        // pattern includes minute => TOP_OF_MINUTE
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rc.getPeriodicityType());
        assertEquals(tz, rc.getTimeZone());
        assertEquals(locale, rc.getLocale());
    }

    @Test
    public void testComputePeriodicityType_nullPattern_returnsERRONEOUS() {
        RollingCalendar rc = new RollingCalendar(null);
        // computePeriodicityType is called in constructor, but we also call it explicitly
        assertEquals(PeriodicityType.ERRONEOUS, rc.computePeriodicityType());
    }

    /* --------------------------------------------------------------------- */
    /* 2.  isCollisionFree – normal and edge cases                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsCollisionFree_hourPattern_returnsTrue() {
        // pattern includes hour, should be TOP_OF_HOUR and collision‑free
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType());
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_dayPattern_returnsFalseDueToCollision() {
        // pattern only contains day-of-month => TOP_OF_DAY but collisions exist
        RollingCalendar rc = new RollingCalendar("dd");
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType());
        // 31‑day collision (01 Jan vs 01 Feb) makes it not collision‑free
        assertFalse(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_weekPattern_returnsTrue() {
        // pattern that contains week number – TOP_OF_WEEK – should be collision‑free
        RollingCalendar rc = new RollingCalendar("ww");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType());
        assertTrue(rc.isCollisionFree());
    }

    /* --------------------------------------------------------------------- */
    /* 3.  printPeriodicity – verify correct message is logged              */
    /* --------------------------------------------------------------------- */

    private static class TestContextAwareBase extends ContextAwareBase {
        String lastInfo = null;

        @Override
        public void addInfo(String msg) {
            lastInfo = msg;
        }
    }

    @Test
    public void testPrintPeriodicity_topOfHour_message() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        TestContextAwareBase cab = new TestContextAwareBase();
        rc.printPeriodicity(cab);
        assertEquals("Roll-over at the top of every hour.", cab.lastInfo);
    }

    @Test
    public void testPrintPeriodicity_unknown_message() {
        // Force an erroneous periodicity by passing a pattern that never changes
        RollingCalendar rc = new RollingCalendar(null);
        TestContextAwareBase cab = new TestContextAwareBase();
        rc.printPeriodicity(cab);
        assertEquals("Unknown periodicity.", cab.lastInfo);
    }

    /* --------------------------------------------------------------------- */
    /* 4.  periodBarriersCrossed – normal operation and illegal arguments   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPeriodBarriersCrossed_topOfSecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss");
        long start = Instant.parse("2022-03-15T12:34:56.100Z").toEpochMilli();
        long end   = Instant.parse("2022-03-15T12:35:01.900Z").toEpochMilli();
        // 5 seconds + 0 (fractional part ignored) => 5
        assertEquals(5L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void testPeriodBarriersCrossed_topOfDay() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        long start = Instant.parse("2022-01-01T03:00:00Z").toEpochMilli();
        long end   = Instant.parse("2022-01-04T22:00:00Z").toEpochMilli();
        // 3 full days between the *floored* start (2022‑01‑01) and end (2022‑01‑04)
        assertEquals(3L, rc.periodBarriersCrossed(start, end));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPeriodBarriersCrossed_startAfterEnd_throws() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss");
        long start = 2000L;
        long end   = 1000L;
        rc.periodBarriersCrossed(start, end);
    }

    @Test(expected = IllegalStateException.class)
    public void testPeriodBarriersCrossed_erroneousPeriodicity_throws() {
        RollingCalendar rc = new RollingCalendar(null); // ERRONEOUS
        rc.periodBarriersCrossed(0L, 1000L);
    }

    /* --------------------------------------------------------------------- */
    /* 5.  diffInMonths – normal and edge cases                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDiffInMonths_simple() {
        long jan2020 = Instant.parse("2020-01-15T00:00:00Z").toEpochMilli();
        long apr2021 = Instant.parse("2021-04-10T00:00:00Z").toEpochMilli();
        // 1 year = 12 months, plus 3 extra months => 15
        assertEquals(15, RollingCalendar.diffInMonths(jan2020, apr2021));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDiffInMonths_startAfterEnd_throws() {
        long later = Instant.parse("2022-01-01T00:00:00Z").toEpochMilli();
        long earlier = Instant.parse("2021-01-01T00:00:00Z").toEpochMilli();
        RollingCalendar.diffInMonths(later, earlier);
    }

    /* --------------------------------------------------------------------- */
    /* 6.  getEndOfNextNthPeriod / getNextTriggeringDate                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetEndOfNextNthPeriod_topOfMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm");
        Instant base = Instant.parse("2022-03-15T12:34:45.123Z");
        // Next minute boundary after 2 minutes => 12:36:00.000
        Instant expected = Instant.parse("2022-03-15T12:36:00.000Z");
        assertEquals(expected, rc.getEndOfNextNthPeriod(base, 2));
    }

    @Test
    public void testGetNextTriggeringDate_topOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        Instant base = Instant.parse("2022-03-15T12:34:56Z");
        // Next top of hour => 13:00:00.000
        Instant expected = Instant.parse("2022-03-15T13:00:00.000Z");
        assertEquals(expected, rc.getNextTriggeringDate(base));
    }

    /* --------------------------------------------------------------------- */
    /* 7.  getStartOfCurrentPeriodWithGMTOffsetCorrection                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_UTC() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH-mm-ss");
        // 2022‑03‑15T12:34:56.789Z
        long now = Instant.parse("2022-03-15T12:34:56.789Z").toEpochMilli();
        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, TimeZone.getTimeZone("UTC"));
        // Expected start of the second = 2022‑03‑15T12:34:56.000Z
        long expected = Instant.parse("2022-03-15T12:34:56.000Z").toEpochMilli();
        assertEquals(expected, start);
    }

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_WithDST() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // Choose a date that is in daylight‑saving time for New York (e.g., 2022‑07‑01)
        long now = Instant.parse("2022-07-01T10:15:30Z").toEpochMilli(); // 06:15:30 EDT (UTC‑4)
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);
        // The start of the day in New York is 2022‑07‑01T04:00:00Z (midnight local)
        long expected = Instant.parse("2022-07-01T04:00:00Z").toEpochMilli();
        assertEquals(expected, start);
    }

    /* --------------------------------------------------------------------- */
    /* 8.  Utility: ensure computePeriodicityType works for several patterns  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testComputePeriodicityType_variousPatterns() {
        RollingCalendar rcMs = new RollingCalendar("yyyy-MM-dd-HH-mm-ss.SSS");
        assertEquals(PeriodicityType.TOP_OF_MILLISECOND, rcMs.computePeriodicityType());

        RollingCalendar rcSec = new RollingCalendar("yyyy-MM-dd-HH-mm-ss");
        assertEquals(PeriodicityType.TOP_OF_SECOND, rcSec.computePeriodicityType());

        RollingCalendar rcMin = new RollingCalendar("yyyy-MM-dd-HH-mm");
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rcMin.computePeriodicityType());

        RollingCalendar rcHour = new RollingCalendar("yyyy-MM-dd-HH");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rcHour.computePeriodicityType());

        RollingCalendar rcDay = new RollingCalendar("yyyy-MM-dd");
        assertEquals(PeriodicityType.TOP_OF_DAY, rcDay.computePeriodicityType());

        RollingCalendar rcWeek = new RollingCalendar("ww");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rcWeek.computePeriodicityType());

        RollingCalendar rcMonth = new RollingCalendar("yyyy-MM");
        assertEquals(PeriodicityType.TOP_OF_MONTH, rcMonth.computePeriodicityType());
    }
}
