package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_getEndOfNextNthPeriod_7_STest {

    @Test
    public void testGetEndOfNextNthPeriod() {
        // Arrange – create a RollingCalendar that rolls daily in UTC
        RollingCalendar rc = new RollingCalendar();
        // RollingCalendar expects a ContextAware; a plain ContextAwareBase works fine for the test
        rc.setContext(new ContextAwareBase());
        rc.setDatePattern("'.'yyyy-MM-dd");               // daily pattern
        rc.setTimeZone(TimeZone.getTimeZone("UTC"));      // force UTC to make the test deterministic

        // A known instant: 2023‑03‑15T10:30:45Z
        Instant baseInstant = Instant.parse("2023-03-15T10:30:45Z");

        // Act – ask for the end of the next 1st period (i.e. the start of the next day)
        Instant endOfNextDay = rc.getEndOfNextNthPeriod(baseInstant, 1);
        // Act – ask for the end of the next 2nd period (i.e. the start of the day after next)
        Instant endOfDayAfterNext = rc.getEndOfNextNthPeriod(baseInstant, 2);

        // Assert – the expected instants are midnight UTC of the following days
        Instant expectedEndOfNextDay = Instant.parse("2023-03-16T00:00:00Z");
        Instant expectedEndOfDayAfterNext = Instant.parse("2023-03-17T00:00:00Z");

        assertEquals("The end of the next daily period is incorrect", expectedEndOfNextDay, endOfNextDay);
        assertEquals("The end of the second daily period is incorrect", expectedEndOfDayAfterNext, endOfDayAfterNext);
    }
}
