package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.junit.Before;
import java.time.Instant;
import java.time.ZoneId;
import java.util.TimeZone;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RollingCalendarTest {

    // -------------------------------------------------------------------------
    // Helper to capture messages sent to ContextAwareBase
    // -------------------------------------------------------------------------
    private static class CapturingContextAware extends ContextAwareBase {
        private final List<String> infos = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        public List<String> getInfos() {
            return infos;
        }
    }

    // -------------------------------------------------------------------------
    // Test computePeriodicityType()
    // -------------------------------------------------------------------------
    @Test
    public void testComputePeriodicityType_WithMillisecondsPattern_ReturnsTopOfMillisecond() {
        // pattern contains milliseconds -> the smallest period is a millisecond
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH-mm-ss.SSS");
        assertEquals(PeriodicityType.TOP_OF_MILLISECOND, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_WithSecondPattern_ReturnsTopOfSecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH-mm-ss");
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_WithMinutePattern_ReturnsTopOfMinute() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH-mm");
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_WithInvalidPattern_ReturnsErroneous() {
        RollingCalendar rc = new RollingCalendar(null);
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType());
    }

    // -------------------------------------------------------------------------
    // Test isCollisionFree()
    // -------------------------------------------------------------------------
    @Test
    public void testIsCollisionFree_TopOfHour_NoCollision() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH");
        // with hour precision there is no collision for the 12‑hour delta used in the check
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_TopOfDay_NoCollision() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_TopOfWeek_NoCollision() {
        RollingCalendar rc = new RollingCalendar("ww");
        assertTrue(rc.isCollisionFree());
    }

    // -------------------------------------------------------------------------
    // Test printPeriodicity()
    // -------------------------------------------------------------------------
    @Test
    public void testPrintPeriodicity_OutputsCorrectMessage() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH-mm-ss.SSS");
        CapturingContextAware cab = new CapturingContextAware();

        rc.printPeriodicity(cab);
        assertThat(cab.getInfos(), hasSize(1));
        assertThat(cab.getInfos().get(0), containsString("millisecond"));
    }

    @Test
    public void testPrintPeriodicity_UnknownPeriodicity() {
        // Force an erroneous periodicity by giving a pattern that cannot be parsed
        RollingCalendar rc = new RollingCalendar(null);
        CapturingContextAware cab = new CapturingContextAware();

        rc.printPeriodicity(cab);
        assertThat(cab.getInfos(), hasSize(1));
        assertThat(cab.getInfos().get(0), containsString("Unknown periodicity"));
    }

    // -------------------------------------------------------------------------
    // Test periodBarriersCrossed()
    // -------------------------------------------------------------------------
    @Test
    public void testPeriodBarriersCrossed_TopOfHour_OneHourDifference() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH");
        long start = 0L;                       // 1970‑01‑01 00:00:00 GMT
        long end   = CoreConstants.MILLIS_IN_ONE_HOUR; // exactly one hour later

        long barriers = rc.periodBarriersCrossed(start, end);
        assertEquals(1L, barriers);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPeriodBarriersCrossed_StartAfterEnd_ThrowsException() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH-mm-ss");
        rc.periodBarriersCrossed(1000L, 0L);
    }

    // -------------------------------------------------------------------------
    // Test diffInMonths()
    // -------------------------------------------------------------------------
    @Test
    public void testDiffInMonths_SameMonth_ReturnsZero() {
        long start = Instant.parse("2022-03-10T12:00:00Z").toEpochMilli();
        long end   = Instant.parse("2022-03-25T08:30:00Z").toEpochMilli();

        assertEquals(0, RollingCalendar.diffInMonths(start, end));
    }

    @Test
    public void testDiffInMonths_CrossYear_ReturnsCorrectCount() {
        long start = Instant.parse("2020-11-15T00:00:00Z").toEpochMilli();
        long end   = Instant.parse("2022-02-05T00:00:00Z").toEpochMilli();

        // Nov 2020 -> Feb 2022 = 15 months
        assertEquals(15, RollingCalendar.diffInMonths(start, end));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDiffInMonths_StartAfterEnd_ThrowsException() {
        long start = Instant.parse("2022-01-01T00:00:00Z").toEpochMilli();
        long end   = Instant.parse("2021-12-31T23:59:59Z").toEpochMilli();
        RollingCalendar.diffInMonths(start, end);
    }

    // -------------------------------------------------------------------------
    // Test getNextTriggeringDate()
    // -------------------------------------------------------------------------
    @Test
    public void testGetNextTriggeringDate_TopOfSecond_BoundsToNextSecond() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH-mm-ss");
        // 1.234 seconds after epoch
        Instant now = Instant.ofEpochMilli(1234L);
        Instant next = rc.getNextTriggeringDate(now);
        // next whole second = 2000 ms
        assertEquals(2000L, next.toEpochMilli());
    }

    // -------------------------------------------------------------------------
    // Test getEndOfNextNthPeriod()
    // -------------------------------------------------------------------------
    @Test
    public void testGetEndOfNextNthPeriod_TopOfMinute_TwoPeriodsAhead() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH-mm");
        Instant now = Instant.ofEpochMilli(30_000L); // 30 seconds after epoch
        // two minutes ahead => 2 * 60_000 = 120_000 ms
        Instant expected = Instant.ofEpochMilli(120_000L);
        assertEquals(expected, rc.getEndOfNextNthPeriod(now, 2));
    }

    // -------------------------------------------------------------------------
    // Test getStartOfCurrentPeriodWithGMTOffsetCorrection()
    // -------------------------------------------------------------------------
    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_UtcTimezone() {
        // Use UTC so offset = 0, making the method behave like a simple floor
        TimeZone utc = TimeZone.getTimeZone("UTC");
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", utc, Locale.US);
        // Choose an arbitrary instant: 2021‑07‑15 13:45:27.123 UTC
        Instant instant = Instant.parse("2021-07-15T13:45:27.123Z");
        long corrected = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(instant.toEpochMilli(), utc);
        // The start of the day (midnight) in UTC is 2021‑07‑15T00:00:00Z
        long expected = Instant.parse("2021-07-15T00:00:00Z").toEpochMilli();
        assertEquals(expected, corrected);
    }

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_WithDstShift() {
        // New York switches from EST (UTC‑5) to EDT (UTC‑4) on 2021‑03‑14 at 02:00 local time
        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH", ny, Locale.US);

        // Instant just after the DST forward jump: 2021‑03‑14T07:30:00Z == 2021‑03‑14 03:30 EDT
        Instant afterDst = Instant.parse("2021-03-14T07:30:00Z");
        long corrected = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(afterDst.toEpochMilli(), ny);

        // The start of the hour (03:00 EDT) in UTC is 2021‑03‑14T07:00:00Z
        long expected = Instant.parse("2021-03-14T07:00:00Z").toEpochMilli();
        assertEquals(expected, corrected);
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks for innerGetEndOfThisPeriod via public API
    // -------------------------------------------------------------------------
    @Test
    public void testGetNextTriggeringDate_TopOfDay_BoundsToMidnight() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // 2022‑01‑01 13:45:00 UTC
        Instant now = Instant.parse("2022-01-01T13:45:00Z");
        Instant next = rc.getNextTriggeringDate(now);
        // next day midnight
        Instant expected = Instant.parse("2022-01-02T00:00:00Z");
        assertEquals(expected, next);
    }
}
