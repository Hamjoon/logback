package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendarTest {

    /**
     * Helper to create a RollingCalendar with a given pattern and verify the detected
     * periodicity type.
     */
    private void assertPeriodicity(String pattern, PeriodicityType expected) {
        RollingCalendar rc = new RollingCalendar(pattern);
        assertEquals("Pattern: " + pattern, expected, rc.getPeriodicityType());
    }

    @Test
    public void testComputePeriodicityType_Millisecond() {
        // pattern contains milliseconds → TOP_OF_MILLISECOND
        assertPeriodicity("yyyy-MM-dd_HH-mm-ss.SSS", PeriodicityType.TOP_OF_MILLISECOND);
    }

    @Test
    public void testComputePeriodicityType_Second() {
        // pattern contains seconds but not milliseconds → TOP_OF_SECOND
        assertPeriodicity("yyyy-MM-dd_HH-mm-ss", PeriodicityType.TOP_OF_SECOND);
    }

    @Test
    public void testComputePeriodicityType_Minute() {
        // pattern contains minutes but not seconds → TOP_OF_MINUTE
        assertPeriodicity("yyyy-MM-dd_HH-mm", PeriodicityType.TOP_OF_MINUTE);
    }

    @Test
    public void testComputePeriodicityType_Hour() {
        // pattern contains hour but not minute → TOP_OF_HOUR
        assertPeriodicity("yyyy-MM-dd_HH", PeriodicityType.TOP_OF_HOUR);
    }

    @Test
    public void testComputePeriodicityType_Day() {
        // pattern contains only date → TOP_OF_DAY
        assertPeriodicity("yyyy-MM-dd", PeriodicityType.TOP_OF_DAY);
    }

    @Test
    public void testIsCollisionFree_Hour_NoCollision() {
        // "yyyy-MM-dd_HH" changes every hour, no collision for 12‑hour delta
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH");
        assertTrue(rc.isCollisionFree());
    }

    @Test
    public void testIsCollisionFree_Hour_WithCollision() {
        // 12‑hour clock pattern "hh" repeats every 12 hours → collision
        RollingCalendar rc = new RollingCalendar("hh");
        // The periodicity will be TOP_OF_HOUR, but collision detection should fail
        assertFalse(rc.isCollisionFree());
    }

    @Test
    public void testPrintPeriodicity() {
        // Capture the info message emitted by printPeriodicity
        ContextAwareBase captor = new ContextAwareBase() {
            String lastInfo = null;

            @Override
            public void addInfo(String msg) {
                lastInfo = msg;
            }
        };

        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH-mm-ss");
        rc.printPeriodicity(captor);

        // For the given pattern we expect TOP_OF_SECOND
        assertEquals("Roll-over every second.", captor.lastInfo);
    }

    @Test
    public void testPeriodBarriersCrossed_TopOfDay() {
        // Use a pattern that resolves to TOP_OF_DAY
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        long start = 0L; // epoch
        // 2 full days + 5 hours later
        long end = 2 * CoreConstants.MILLIS_IN_ONE_DAY + 5 * CoreConstants.MILLIS_IN_ONE_HOUR;

        long barriers = rc.periodBarriersCrossed(start, end);
        // Only full day barriers should be counted → 2
        assertEquals(2L, barriers);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPeriodBarriersCrossed_StartAfterEnd() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        rc.periodBarriersCrossed(1000L, 0L);
    }

    @Test
    public void testDiffInMonths_Simple() {
        // Jan 15 2020 -> Mar 10 2020 = 2 months
        Calendar cal = Calendar.getInstance();
        cal.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        long start = cal.getTimeInMillis();

        cal.set(2020, Calendar.MARCH, 10, 0, 0, 0);
        long end = cal.getTimeInMillis();

        assertEquals(2, RollingCalendar.diffInMonths(start, end));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDiffInMonths_StartAfterEnd() {
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.JANUARY, 1);
        long start = cal.getTimeInMillis();
        cal.set(2020, Calendar.JANUARY, 1);
        long end = cal.getTimeInMillis();

        RollingCalendar.diffInMonths(start, end);
    }

    @Test
    public void testGetEndOfNextNthPeriod_TopOfHour() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH");
        // Instant at 2022-01-01T10:15:30Z
        java.time.Instant instant = java.time.Instant.parse("2022-01-01T10:15:30Z");
        java.time.Instant next = rc.getEndOfNextNthPeriod(instant, 1);
        // Should be the start of the next hour: 2022-01-01T11:00:00Z
        assertEquals(java.time.Instant.parse("2022-01-01T11:00:00Z"), next);
    }

    @Test
    public void testGetStartOfCurrentPeriodWithGMTOffsetCorrection_TimeZoneWithOffset() {
        // Use a timezone with a known offset (GMT+02:00, no DST for simplicity)
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH-mm-ss", tz, Locale.US);
        // Choose a timestamp that is not on a hour boundary: 2022-03-01T01:30:00Z
        long now = java.time.Instant.parse("2022-03-01T01:30:00Z").toEpochMilli();

        long corrected = rc.getStartOfCurrentPeriodWithGMTOffsetCorrection(now, tz);

        // The start of the current hour in UTC is 2022-03-01T01:00:00Z (epoch 1646096400000)
        // Adding the GMT offset (+2h) yields 2022-03-01T03:00:00Z
        long expected = java.time.Instant.parse("2022-03-01T03:00:00Z").toEpochMilli();
        assertEquals(expected, corrected);
    }

    @Test
    public void testGetNextTriggeringDate_TopOfDay() {
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        java.time.Instant instant = java.time.Instant.parse("2022-12-31T23:45:00Z");
        java.time.Instant next = rc.getNextTriggeringDate(instant);
        // Next day start: 2023-01-01T00:00:00Z
        assertEquals(java.time.Instant.parse("2023-01-01T00:00:00Z"), next);
    }

    @Test
    public void testConstructor_WithTimeZoneAndLocale() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        Locale locale = Locale.US;
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd_HH-mm-ss", tz, locale);
        assertEquals(tz, rc.getTimeZone());
        assertEquals(locale, rc.getLocale());
        // pattern includes seconds → TOP_OF_SECOND
        assertEquals(PeriodicityType.TOP_OF_SECOND, rc.getPeriodicityType());
    }
}
