package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_getNextTriggeringDate_8_SBTest {

    @Test
    public void testGetNextTriggeringDate() {
        // Arrange – create a RollingCalendar that rolls daily in UTC
        RollingCalendar rc = new RollingCalendar();
        rc.setContext(new ContextBase());
        rc.setTimeZone(TimeZone.getTimeZone("UTC"));
        // The pattern ".yyyy-MM-dd" tells RollingCalendar to use daily periodicity
        rc.setDatePattern("'.'yyyy-MM-dd");

        // Input instant: 2023‑01‑01 10:15:30 UTC
        Instant input = Instant.parse("2023-01-01T10:15:30Z");
        // Expected next triggering instant: start of the next day (2023‑01‑02 00:00:00 UTC)
        Instant expected = Instant.parse("2023-01-02T00:00:00Z");

        // Act
        Instant actual = rc.getNextTriggeringDate(input);

        // Assert
        assertEquals("The next triggering date should be the start of the next day in UTC",
                expected, actual);
    }
}
