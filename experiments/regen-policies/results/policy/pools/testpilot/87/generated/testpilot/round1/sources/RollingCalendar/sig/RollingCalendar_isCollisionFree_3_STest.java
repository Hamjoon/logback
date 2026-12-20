package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingCalendar_isCollisionFree_3_STest {

    @Test
    public void testIsCollisionFree() {
        // ----- Scenario 1: pattern does NOT contain the hour field while rolling hourly -----
        RollingCalendar hourlyCalendar = new RollingCalendar();
        // pattern that only contains day precision -> collisions when rolling hourly
        hourlyCalendar.setDatePattern("yyyy-MM-dd");
        // set the periodicity to hourly (TOP_OF_HOUR)
        hourlyCalendar.setPeriodicityType(RollingCalendar.PeriodicityType.TOP_OF_HOUR);
        // Expect false because the pattern cannot distinguish different hours
        assertFalse("Pattern without hour field should not be collision‑free for hourly rolling",
                hourlyCalendar.isCollisionFree());

        // ----- Scenario 2: pattern contains the hour field while rolling hourly -----
        RollingCalendar hourlyCalendarOk = new RollingCalendar();
        // pattern that includes hour precision -> no collisions for hourly rolling
        hourlyCalendarOk.setDatePattern("yyyy-MM-dd-HH");
        hourlyCalendarOk.setPeriodicityType(RollingCalendar.PeriodicityType.TOP_OF_HOUR);
        // Expect true because the pattern can differentiate each hour
        assertTrue("Pattern with hour field should be collision‑free for hourly rolling",
                hourlyCalendarOk.isCollisionFree());

        // ----- Additional sanity check: daily rolling with a day‑only pattern -----
        RollingCalendar dailyCalendar = new RollingCalendar();
        dailyCalendar.setDatePattern("yyyy-MM-dd");
        dailyCalendar.setPeriodicityType(RollingCalendar.PeriodicityType.TOP_OF_DAY);
        // Daily rolling with a day‑only pattern is collision‑free
        assertTrue("Day‑only pattern should be collision‑free for daily rolling",
                dailyCalendar.isCollisionFree());

        // ----- Additional sanity check: daily rolling with an hour‑level pattern -----
        RollingCalendar dailyCalendarBad = new RollingCalendar();
        dailyCalendarBad.setDatePattern("yyyy-MM-dd-HH");
        dailyCalendarBad.setPeriodicityType(RollingCalendar.PeriodicityType.TOP_OF_DAY);
        // Having a finer granularity than the rolling period is still collision‑free
        // (the method only cares about missing granularity, not extra granularity)
        assertTrue("Hour‑level pattern should also be collision‑free for daily rolling",
                dailyCalendarBad.isCollisionFree());
    }
}
