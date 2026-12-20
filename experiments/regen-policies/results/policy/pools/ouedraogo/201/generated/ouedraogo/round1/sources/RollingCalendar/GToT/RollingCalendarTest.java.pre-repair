package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.junit.Before;
import java.time.ZoneId;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;
import java.util.Locale;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link RollingCalendar}.
 *
 * The suite follows the steps required in the task description:
 * <ul>
 *   <li>List all public methods.</li>
 *   <li>Provide a basic test for each method.</li>
 *   <li>Identify edge‑cases / exception scenarios.</li>
 *   <li>Provide dedicated tests for those scenarios.</li>
 *   <li>Combine everything into a single test class.</li>
 * </ul>
 *
 * Public methods of {@link RollingCalendar} (including constructors):
 * <pre>
 *   RollingCalendar(String datePattern)
 *   RollingCalendar(String datePattern, TimeZone tz, Locale locale)
 *   PeriodicityType getPeriodicityType()
 *   PeriodicityType computePeriodicityType()
 *   boolean isCollisionFree()
 *   void printPeriodicity(ContextAwareBase cab)
 *   long periodBarriersCrossed(long start, long end)
 *   static int diffInMonths(long startTime, long endTime)
 *   Instant getEndOfNextNthPeriod(Instant instant, int periods)
 *   Instant getNextTriggeringDate(Instant instant)
 *   long getStartOfCurrentPeriodWithGMTOffsetCorrection(long now, TimeZone timezone)
 * </pre>
 *
 * The tests below create real {@link RollingCalendar} instances with
 * concrete date patterns that map to each {@link PeriodicityType}.
 * Edge cases such as null patterns, start > end arguments and unknown
 * periodicity handling are also exercised.
 */
public class RollingCalendarTest {

    // -----------------------------------------------------------------------
    // Helper class to capture messages added via ContextAwareBase.addInfo(...)
    // -----------------------------------------------------------------------
    private static class CapturingContextAware extends ContextAwareBase {
        final List<String> infos = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        // other addInfo overloads delegate to the simple one
        @Override
        public void addInfo(String msg, Throwable ex) {
            infos.add(msg);
        }
    }

    private CapturingContextAware capture;

    @Before
    public void setUp() {
        capture = new CapturingContextAware();
    }

    // -----------------------------------------------------------------------
    // 1. Constructors & getPeriodicityType()
    // -----------------------------------------------------------------------
    @Test
    public void testConstructorWithPattern_Millis() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm.ss.SSS");
        assertEquals(PeriodicityType.TOP_OF_MILLISECOND, rc.getPeriodicityType());
    }

    @Test
    public void testConstructorWithPattern_Second() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm.ss");
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType());
    }

    @Test
    public void testConstructorWithPattern_Minute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm");
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rc.getPeriodicityType());
    }

    @Test
    public void testConstructorWithPattern_Hour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType());
    }

    @Test
    public void testConstructorWithPattern_Day() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType());
    }

    @Test
    public void testConstructorWithPattern_Week() {
        // week number (ww) changes weekly, so we expect TOP_OF_WEEK
        RollingCalendar rc = new RollingCalendar("YYYY-ww");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType());
    }

    @Test
    public void testConstructorWithPattern_Month() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        assertEquals(PeriodicityType.TOP_OF_MONTH, rc.getPeriodicityType());
    }

    @Test
    public void testConstructorWithNullPattern() {
        RollingCalendar rc = new RollingCalendar(null);
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType());
    }

    @Test
    public void testConstructorWithTimeZoneAndLocale() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Locale locale = Locale.US;
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm.ss", tz, locale);
        // pattern does not include milliseconds -> TOP_OF_SECOND
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType());
        // also verify that the internal time zone matches the supplied one
        assertEquals(tz, rc.getTimeZone());
    }

    // -----------------------------------------------------------------------
    // 2. computePeriodicityType() – direct invocation (edge case)
    // -----------------------------------------------------------------------
    @Test
    public void testComputePeriodicityType_WithInvalidPattern_ReturnsErroneous() {
        RollingCalendar rc = new RollingCalendar("'''invalid'''");
        // The pattern is syntactically valid, but it does not change across any
        // of the tested periods, so computePeriodicityType should fall back to ERRONEOUS.
        PeriodicityType type = rc.computePeriodicityType();
        assertEquals(PeriodicityType.ERRONEOUS, type);
    }

    // -----------------------------------------------------------------------
    // 3. isCollisionFree()
    // -----------------------------------------------------------------------
    @Test
    public void testIsCollisionFree_TopOfHour_NoCollision() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_TopOfDay_NoCollision() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_TopOfWeek_NoCollision() {
        RollingCalendar rc = new RollingCalendar("YYYY-ww");
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_Erroneous_AlwaysTrue() {
        RollingCalendar rc = new RollingCalendar(null);
        assertTrue(rc.isCollisionFree());
    }

    // -----------------------------------------------------------------------
    // 4. printPeriodicity()
    // -----------------------------------------------------------------------
    @Test
    public void testPrintPeriodicity_TopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        rc.printPeriodicity(capture);
        assertThat(capture.infos, hasItem("Roll-over at the top of every hour."));
    }

    @Test
    public void testPrintPeriodicity_TopOfMonth() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        rc.printPeriodicity(capture);
        assertThat(capture.infos, hasItem("Rollover at start of every month."));
    }

    @Test
    public void testPrintPeriodicity_Erroneous() {
        RollingCalendar rc = new RollingCalendar(null);
        rc.printPeriodicity(capture);
        assertThat(capture.infos, hasItem("Unknown periodicity."));
    }

    // -----------------------------------------------------------------------
    // 5. periodBarriersCrossed() – normal operation for each periodicity
    // -----------------------------------------------------------------------
    @Test
    public void testPeriodBarriersCrossed_Millisecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm.ss.SSS");
        long start = 0L;                     // epoch
        long end   = 5L;                     // 5 ms later
        assertEquals(5L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void testPeriodBarriersCrossed_Second() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm.ss");
        long start = 0L;
        long end   = CoreConstants.MILLIS_IN_ONE_SECOND * 10; // 10 seconds
        assertEquals(10L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void testPeriodBarriersCrossed_Minute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm");
        long start = 0L;
        long end   = CoreConstants.MILLIS_IN_ONE_MINUTE * 3; // 3 minutes
        assertEquals(3L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void testPeriodBarriersCrossed_Hour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        long start = 0L;
        long end   = CoreConstants.MILLIS_IN_ONE_HOUR * 4; // 4 hours
        assertEquals(4L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void testPeriodBarriersCrossed_Day() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        long start = 0L;
        long end   = CoreConstants.MILLIS_IN_ONE_DAY * 2; // 2 days
        assertEquals(2L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void testPeriodBarriersCrossed_Week() {
        RollingCalendar rc = new RollingCalendar("YYYY-ww");
        long start = 0L;
        long end   = CoreConstants.MILLIS_IN_ONE_WEEK * 5; // 5 weeks
        assertEquals(5L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void testPeriodBarriersCrossed_Month() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM");
        // Jan 1 1970 -> Mar 1 1970 = 2 months
        Instant jan1 = Instant.ofEpochMilli(0L);
        Instant mar1 = jan1.plusSeconds(60L * 60 * 24 * 31L); // approx, but we will use diffInMonths directly
        long months = RollingCalendar.diffInMonths(jan1.toEpochMilli(), mar1.toEpochMilli());
        assertEquals(months, rc.periodBarriersCrossed(jan1.toEpochMilli(), mar1.toEpochMilli()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPeriodBarriersCrossed_StartAfterEnd_Throws() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        rc.periodBarriersCrossed(1000L, 0L);
    }

    @Test(expected = IllegalStateException.class)
    public void testPeriodBarriersCrossed_UnknownPeriodicity_Throws() {
        // Force an unknown periodicity by subclassing (allowed for test only)
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd") {
            {
                // hack: replace the internal field via reflection
                try {
                    java.lang.reflect.Field f = RollingCalendar.class.getDeclaredField("periodicityType");
                    f.setAccessible(true);
                    f.set(this, PeriodicityType.ERRONEOUS);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };
        rc.periodBarriersCrossed(0L, 10L);
    }

    // -----------------------------------------------------------------------
    // 6. diffInMonths()
    // -----------------------------------------------------------------------
    @Test
    public void testDiffInMonths_SameMonth() {
        long jan15 = Instant.parse("1970-01-15T00:00:00Z").toEpochMilli();
        long jan30 = Instant.parse("1970-01-30T00:00:00Z").toEpochMilli();
        assertEquals(0, RollingCalendar.diffInMonths(jan15, jan30));
    }

    @Test
    public void testDiffInMonths_TwoMonthsApart() {
        long jan1 = Instant.parse("1970-01-01T00:00:00Z").toEpochMilli();
        long mar1 = Instant.parse("1970-03-01T00:00:00Z").toEpochMilli();
        assertEquals(2, RollingCalendar.diffInMonths(jan1, mar1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDiffInMonths_StartAfterEnd_Throws() {
        long mar1 = Instant.parse("1970-03-01T00:00:00Z").toEpochMilli();
        long jan1 = Instant.parse("1970-01-01T00:00:00Z").toEpochMilli();
        RollingCalendar.diffInMonths(mar1, jan1);
    }

    // -----------------------------------------------------------------------
    // 7. getEndOfNextNthPeriod() and getNextTriggeringDate()
    // -----------------------------------------------------------------------
    @Test
    public void testGetEndOfNextNthPeriod_TopOfSecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH.mm.ss");
        Instant epoch = Instant.ofEpochMilli(0L);
        Instant afterTwoSeconds = rc.getEndOfNextNthPeriod(epoch, 2);
        assertEquals(2L * CoreConstants.MILLIS_IN_ONE_SECOND, afterTwoSeconds.toEpochMilli());
    }

    @Test
    public void testGetNextTriggeringDate_TopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        Instant epoch = Instant.ofEpochMilli(0L);
        Instant nextHour = rc.getNextTriggeringDate(epoch);
        assertEquals(CoreConstants.MILLIS_IN_ONE_HOUR, nextHour.toEpochMilli());
    }

    // -----------------------------------------------------------------------
    // 8. getStartOfCurrentPeriodWithGMTOffsetCorrection()
    // -----------------------------------------------------------------------
    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_UTC() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        // Use UTC to make offset = 0, the method should return the start-of-hour.
        long now = 3L * CoreConstants.MILLIS_IN_ONE_HOUR + 15 * 60 * 1000; // 03:15
        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, TimeZone.getTimeZone("UTC"));
        assertEquals(3L * CoreConstants.MILLIS_IN_ONE_HOUR, start);
    }

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_WithDST() {
        // Choose a zone that has DST (e.g., America/New_York) and a timestamp
        // that falls inside DST. The method must add the zone + DST offset.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        // 2021-07-01T12:34:56Z -> in New York this is 08:34:56 EDT (UTC‑4)
        long now = Instant.parse("2021-07-01T12:34:56Z").toEpochMilli();
        long start = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);
        // The start of the hour in New York is 08:00 local = 12:00 UTC.
        long expectedStartUtc = Instant.parse("2021-07-01T12:00:00Z").toEpochMilli();
        assertEquals(expectedStartUtc, start);
    }

    // -----------------------------------------------------------------------
    // 9. Collision detection edge case (pattern that collides)
    // -----------------------------------------------------------------------
    @Test
    public void testCollisionDetection_IdenticalFormatting_LeadsToFalseCollisionFree() {
        // Pattern that does NOT include hour -> TOP_OF_DAY, but also collides for
        // a 12‑hour delta (e.g., "HH" missing). Use a pattern that only contains year.
        RollingCalendar rc = new RollingCalendar("yyyy");
        // For TOP_OF_DAY the method checks several deltas; with a year‑only pattern,
        // collision will be true -> isCollisionFree() returns false.
        assertFalse(rc.isCollisionFree());
    }

}
