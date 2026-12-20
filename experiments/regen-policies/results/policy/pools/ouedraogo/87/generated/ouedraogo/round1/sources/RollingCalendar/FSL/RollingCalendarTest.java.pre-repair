package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

import static ch.qos.logback.core.CoreConstants.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class RollingCalendarTest {

    /* --------------------------------------------------------------------- *
     *  Helper method to create a RollingCalendar with the given pattern.
     * --------------------------------------------------------------------- */
    private RollingCalendar rc(String pattern) {
        return new RollingCalendar(pattern, TimeZone.getTimeZone("GMT"), Locale.US);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for computePeriodicityType().
     * --------------------------------------------------------------------- */
    @Test
    public void testComputePeriodicityType_Millisecond() {
        RollingCalendar rc = rc("yyyy-MM-dd-HH.mm.ss.SSS");
        assertEquals(PeriodicityType.TOP_OF_MILLISECOND, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Second() {
        RollingCalendar rc = rc("yyyy-MM-dd-HH.mm.ss");
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Minute() {
        RollingCalendar rc = rc("yyyy-MM-dd-HH.mm");
        assertEquals(PeriodicityType.TOP_OF_MINUTE, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Hour() {
        RollingCalendar rc = rc("yyyy-MM-dd-HH");
        assertEquals(PeriodicityType.TOP_OF_HOUR, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Day() {
        RollingCalendar rc = rc("yyyy-MM-dd");
        assertEquals(PeriodicityType.TOP_OF_DAY, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Week() {
        // 'ww' = week of year (01-53)
        RollingCalendar rc = rc("yyyy-ww");
        assertEquals(PeriodicityType.TOP_OF_WEEK, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Month() {
        RollingCalendar rc = rc("yyyy-MM");
        assertEquals(PeriodicityType.TOP_OF_MONTH, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Erroneous() {
        // pattern that never changes (constant string)
        RollingCalendar rc = rc("'CONST'");
        assertEquals(PeriodicityType.ERRONEOUS, rc.getPeriodicityType());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for isCollisionFree().
     * --------------------------------------------------------------------- */
    @Test
    public void testIsCollisionFree_Hour_24HourClock() {
        // 24‑hour clock does not repeat within the collision windows used.
        RollingCalendar rc = rc("HH");
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_Hour_12HourClock() {
        // 12‑hour clock repeats every 12 hours → collision detected.
        RollingCalendar rc = rc("hh");
        assertFalse(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_Day_DayOfMonth() {
        // Day-of-month repeats after 31 days → collision.
        RollingCalendar rc = rc("dd");
        assertFalse(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_Week_WeekOfYear() {
        // Week-of-year repeats after a few weeks → collision.
        RollingCalendar rc = rc("ww");
        assertFalse(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_Month() {
        // Month pattern is safe – no collision within the checked windows.
        RollingCalendar rc = rc("MM");
        assertTrue(rc.isCollisionFree());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for printPeriodicity().
     * --------------------------------------------------------------------- */
    @Test
    public void testPrintPeriodicity_UsesContextAwareBase() {
        RollingCalendar rc = rc("yyyy-MM-dd-HH.mm.ss"); // TOP_OF_SECOND
        ContextAwareBase mockCab = mock(ContextAwareBase.class);
        rc.printPeriodicity(mockCab);
        verify(mockCab).addInfo("Roll-over every second.");
    }

    @Test
    public void testPrintPeriodicity_Unknown() {
        // Force an erroneous type.
        RollingCalendar rc = rc("'CONST'"); // ERRONEOUS
        ContextAwareBase mockCab = mock(ContextAwareBase.class);
        rc.printPeriodicity(mockCab);
        verify(mockCab).addInfo("Unknown periodicity.");
    }

    /* --------------------------------------------------------------------- *
     *  Tests for periodBarriersCrossed().
     * --------------------------------------------------------------------- */
    @Test
    public void testPeriodBarriersCrossed_Hour() {
        RollingCalendar rc = rc("yyyy-MM-dd-HH"); // TOP_OF_HOUR
        long start = 0L; // epoch
        long end = 3 * MILLIS_IN_ONE_HOUR + 10 * MILLIS_IN_ONE_MINUTE; // 3h10m later
        long crossed = rc.periodBarriersCrossed(start, end);
        assertEquals(3L, crossed);
    }

    @Test
    public void testPeriodBarriersCrossed_Day() {
        RollingCalendar rc = rc("yyyy-MM-dd"); // TOP_OF_DAY
        long start = 0L;
        long end = 2 * MILLIS_IN_ONE_DAY + 5 * MILLIS_IN_ONE_HOUR;
        assertEquals(2L, rc.periodBarriersCrossed(start, end));
    }

    @Test
    public void testPeriodBarriersCrossed_Month() {
        // Use a pattern that yields TOP_OF_MONTH.
        RollingCalendar rc = rc("yyyy-MM");
        // 2020‑01‑15 to 2020‑04‑10  => 3 whole months crossed
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();

        cal.set(2020, Calendar.APRIL, 10, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long end = cal.getTimeInMillis();

        assertEquals(3L, rc.periodBarriersCrossed(start, end));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPeriodBarriersCrossed_StartAfterEnd() {
        RollingCalendar rc = rc("yyyy-MM-dd-HH"); // TOP_OF_HOUR
        rc.periodBarriersCrossed(1000L, 0L);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for diffInMonths().
     * --------------------------------------------------------------------- */
    @Test
    public void testDiffInMonths_SameYear() {
        Calendar start = Calendar.getInstance();
        start.set(2021, Calendar.MARCH, 5, 0, 0, 0);
        start.set(Calendar.MILLISECOND, 0);
        Calendar end = Calendar.getInstance();
        end.set(2021, Calendar.JUNE, 15, 0, 0, 0);
        end.set(Calendar.MILLISECOND, 0);
        int months = RollingCalendar.diffInMonths(start.getTimeInMillis(), end.getTimeInMillis());
        assertEquals(3, months); // March→June = 3 months
    }

    @Test
    public void testDiffInMonths_CrossYear() {
        Calendar start = Calendar.getInstance();
        start.set(2019, Calendar.NOVEMBER, 30, 0, 0, 0);
        start.set(Calendar.MILLISECOND, 0);
        Calendar end = Calendar.getInstance();
        end.set(2021, Calendar.FEBRUARY, 1, 0, 0, 0);
        end.set(Calendar.MILLISECOND, 0);
        int months = RollingCalendar.diffInMonths(start.getTimeInMillis(), end.getTimeInMillis());
        // Nov 2019 → Feb 2021 = (1 year *12) + (1 month) = 13 months
        assertEquals(13, months);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDiffInMonths_StartAfterEnd() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(System.currentTimeMillis());
        RollingCalendar.diffInMonths(cal.getTimeInMillis() + 1000, cal.getTimeInMillis());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getEndOfNextNthPeriod() and getNextTriggeringDate().
     * --------------------------------------------------------------------- */
    @Test
    public void testGetEndOfNextNthPeriod_Minute() {
        RollingCalendar rc = rc("yyyy-MM-dd-HH.mm"); // TOP_OF_MINUTE
        // Instant representing 2022‑03‑10 12:34:56.789 UTC
        Instant instant = ZonedDateTime.of(2022, 3, 10, 12, 34, 56, 789_000_000, ZoneId.of("UTC")).toInstant();
        Instant next = rc.getEndOfNextNthPeriod(instant, 1);
        // Expected: 2022‑03‑10 12:35:00.000
        Instant expected = ZonedDateTime.of(2022, 3, 10, 12, 35, 0, 0, ZoneId.of("UTC")).toInstant();
        assertEquals(expected, next);
    }

    @Test
    public void testGetNextTriggeringDate_Hour() {
        RollingCalendar rc = rc("yyyy-MM-dd-HH"); // TOP_OF_HOUR
        Instant instant = ZonedDateTime.of(2022, 12, 31, 23, 45, 0, 0, ZoneId.of("UTC")).toInstant();
        Instant next = rc.getNextTriggeringDate(instant);
        // Expected: 2023‑01‑01 00:00:00 UTC
        Instant expected = ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC")).toInstant();
        assertEquals(expected, next);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getStartOfCurrentPeriodWithGMTOffsetCorrection().
     * --------------------------------------------------------------------- */
    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_Utc() {
        RollingCalendar rc = rc("yyyy-MM-dd-HH"); // TOP_OF_HOUR
        // Use a time that is not on the hour boundary.
        Instant instant = ZonedDateTime.of(2022, 5, 5, 10, 23, 45, 123_000_000, ZoneId.of("UTC")).toInstant();
        long corrected = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(instant.toEpochMilli(),
                TimeZone.getTimeZone("UTC"));
        // For UTC the correction should be zero, so we expect the start of the hour.
        long expected = ZonedDateTime.of(2022, 5, 5, 10, 0, 0, 0, ZoneId.of("UTC")).toInstant().toEpochMilli();
        assertEquals(expected, corrected);
    }

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_WithOffset() {
        // Use a timezone with a fixed offset (e.g., GMT+02:00) to verify the offset addition.
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        RollingCalendar rc = rc("yyyy-MM-dd-HH"); // TOP_OF_HOUR
        Instant instant = ZonedDateTime.of(2022, 7, 1, 3, 45, 0, 0, ZoneId.of("UTC")).toInstant();
        long corrected = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(instant.toEpochMilli(), tz);
        // The start of the hour in UTC is 03:00. Adding the zone offset (+2h) yields 05:00 UTC.
        long expected = ZonedDateTime.of(2022, 7, 1, 5, 0, 0, 0, ZoneId.of("UTC")).toInstant().toEpochMilli();
        assertEquals(expected, corrected);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for the private collision() helper indirectly via isCollisionFree().
     * --------------------------------------------------------------------- */
    @Test
    public void testCollisionDetection_UsingSamePattern() {
        // Pattern that repeats every hour (HH) – should be collision‑free.
        RollingCalendar rc = rc("HH");
        assertTrue(rc.isCollisionFree());

        // Pattern that repeats every 12 hours (hh) – should NOT be collision‑free.
        RollingCalendar rc12 = rc("hh");
        assertFalse(rc12.isCollisionFree());
    }
}
