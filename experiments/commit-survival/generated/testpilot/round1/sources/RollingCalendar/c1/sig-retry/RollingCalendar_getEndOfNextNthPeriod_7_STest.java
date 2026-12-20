package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.time.Instant;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_getEndOfNextNthPeriod_7_STest {

    @Test
    public void testGetEndOfNextNthPeriod() {
        // Arrange – create a RollingCalendar that rolls daily in UTC
        // RollingCalendar does not have a no‑arg constructor; the required constructor
        // takes the date pattern, a TimeZone and a Locale.
        RollingCalendar rc = new RollingCalendar("'.'yyyy-MM-dd",
                                                TimeZone.getTimeZone("UTC"),
                                                Locale.US);

        // A known instant: 2023‑03‑15T10:30:45Z
        Instant baseInstant = Instant.parse("2023-03-15T10:30:45Z");

        // Act – ask for the end of the next 1st period (i.e. the start of the next day)
        Instant endOfNextDay = Instant.ofEpochMilli(
                rc.getEndOfNextNthPeriod(baseInstant.toEpochMilli(), 1));

        // Act – ask for the end of the next 2nd period (i.e. the start of the day after next)
        Instant endOfDayAfterNext = Instant.ofEpochMilli(
                rc.getEndOfNextNthPeriod(baseInstant.toEpochMilli(), 2));

        // Assert – the expected instants are midnight UTC of the following days
        Instant expectedEndOfNextDay = Instant.parse("2023-03-16T00:00:00Z");
        Instant expectedEndOfDayAfterNext = Instant.parse("2023-03-17T00:00:00Z");

        assertEquals("The end of the next daily period is incorrect",
                     expectedEndOfNextDay, endOfNextDay);
        assertEquals("The end of the second daily period is incorrect",
                     expectedEndOfDayAfterNext, endOfDayAfterNext);
    }
}
