package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_getEndOfNextNthPeriod_7_SBTest {

    @Test
    public void testGetEndOfNextNthPeriod() {
        // Use UTC to make the test deterministic
        TimeZone utc = TimeZone.getTimeZone("UTC");

        // ---------- DAILY periodicity ----------
        RollingCalendar dailyCalendar = new RollingCalendar("yyyy-MM-dd");
        dailyCalendar.setTimeZone(utc);

        Instant instant = Instant.parse("2023-01-01T10:15:30Z");

        // 1 period ahead → start of the next day (midnight UTC)
        Instant expectedNextDay = Instant.parse("2023-01-02T00:00:00Z");
        Instant actualNextDay = dailyCalendar.getEndOfNextNthPeriod(instant, 1);
        assertEquals("Daily: end of next 1st period should be midnight of next day",
                expectedNextDay, actualNextDay);

        // 2 periods ahead → start of the day after next
        Instant expectedDayAfterNext = Instant.parse("2023-01-03T00:00:00Z");
        Instant actualDayAfterNext = dailyCalendar.getEndOfNextNthPeriod(instant, 2);
        assertEquals("Daily: end of next 2nd period should be midnight two days later",
                expectedDayAfterNext, actualDayAfterNext);

        // ---------- HOURLY periodicity ----------
        RollingCalendar hourlyCalendar = new RollingCalendar("yyyy-MM-dd_HH");
        hourlyCalendar.setTimeZone(utc);

        // 1 period ahead → start of the next hour
        Instant expectedNextHour = Instant.parse("2023-01-01T11:00:00Z");
        Instant actualNextHour = hourlyCalendar.getEndOfNextNthPeriod(instant, 1);
        assertEquals("Hourly: end of next 1st period should be the start of the next hour",
                expectedNextHour, actualNextHour);

        // 3 periods ahead → start of the hour three hours later
        Instant expectedThreeHoursLater = Instant.parse("2023-01-01T13:00:00Z");
        Instant actualThreeHoursLater = hourlyCalendar.getEndOfNextNthPeriod(instant, 3);
        assertEquals("Hourly: end of next 3rd period should be three hours later",
                expectedThreeHoursLater, actualThreeHoursLater);
    }
}
