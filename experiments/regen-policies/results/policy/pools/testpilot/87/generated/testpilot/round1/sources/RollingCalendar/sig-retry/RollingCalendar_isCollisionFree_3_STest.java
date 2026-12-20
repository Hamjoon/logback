package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_isCollisionFree_3_STest {

    /**
     * Utility that forces a {@link RollingCalendar} to use the given {@link RollingCalendar.PeriodicityType}
     * regardless of what it would have computed from the date pattern.
     */
    private static void forcePeriodicity(RollingCalendar rc, RollingCalendar.PeriodicityType pt) {
        try {
            Field f = RollingCalendar.class.getDeclaredField("periodicityType");
            f.setAccessible(true);
            f.set(rc, pt);
        } catch (NoSuchFieldException e) {
            // In some Logback versions the field is named simply "periodicity"
            try {
                Field f = RollingCalendar.class.getDeclaredField("periodicity");
                f.setAccessible(true);
                f.set(rc, pt);
            } catch (Exception ex) {
                throw new AssertionError("Unable to set periodicity on RollingCalendar", ex);
            }
        } catch (Exception e) {
            throw new AssertionError("Unable to set periodicity on RollingCalendar", e);
        }
    }

    @Test
    public void testIsCollisionFree() {
        // ----- Scenario 1: pattern does NOT contain the hour field while rolling hourly -----
        RollingCalendar hourlyCalendar = new RollingCalendar("yyyy-MM-dd");
        // force the periodicity to TOP_OF_HOUR (hourly rolling)
        forcePeriodicity(hourlyCalendar, RollingCalendar.PeriodicityType.TOP_OF_HOUR);
        // Expect false because the pattern cannot distinguish different hours
        assertFalse(
                "Pattern without hour field should not be collision‑free for hourly rolling",
                hourlyCalendar.isCollisionFree()
        );

        // ----- Scenario 2: pattern contains the hour field while rolling hourly -----
        RollingCalendar hourlyCalendarOk = new RollingCalendar("yyyy-MM-dd-HH");
        // force the periodicity to TOP_OF_HOUR (hourly rolling)
        forcePeriodicity(hourlyCalendarOk, RollingCalendar.PeriodicityType.TOP_OF_HOUR);
        // Expect true because the pattern can differentiate each hour
        assertTrue(
                "Pattern with hour field should be collision‑free for hourly rolling",
                hourlyCalendarOk.isCollisionFree()
        );

        // ----- Additional sanity check: daily rolling with a day‑only pattern -----
        RollingCalendar dailyCalendar = new RollingCalendar("yyyy-MM-dd");
        // The constructor will automatically detect TOP_OF_DAY for this pattern
        assertTrue(
                "Day‑only pattern should be collision‑free for daily rolling",
                dailyCalendar.isCollisionFree()
        );

        // ----- Additional sanity check: daily rolling with an hour‑level pattern -----
        RollingCalendar dailyCalendarBad = new RollingCalendar("yyyy-MM-dd-HH");
        // Force the periodicity to TOP_OF_DAY (daily rolling) even though the pattern is finer
        forcePeriodicity(dailyCalendarBad, RollingCalendar.PeriodicityType.TOP_OF_DAY);
        // Having a finer granularity than the rolling period is still collision‑free
        // (the method only cares about missing granularity, not extra granularity)
        assertTrue(
                "Hour‑level pattern should also be collision‑free for daily rolling",
                dailyCalendarBad.isCollisionFree()
        );
    }
}
