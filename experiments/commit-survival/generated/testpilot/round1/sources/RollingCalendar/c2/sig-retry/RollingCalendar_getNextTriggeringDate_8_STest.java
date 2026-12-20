package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.time.Instant;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

public class RollingCalendar_getNextTriggeringDate_8_STest {

    @Test
    public void testGetNextTriggeringDate() {
        // Arrange – create a RollingCalendar that rolls daily at UTC midnight
        RollingCalendar rc = new RollingCalendar(
                "yyyy-MM-dd",               // daily pattern → TOP_OF_DAY
                TimeZone.getTimeZone("UTC"),
                Locale.US);

        // Act – ask for the next triggering instant after a known instant
        Instant now = Instant.parse("2023-03-15T10:30:45Z");
        Instant nextTrigger = rc.getNextTriggeringDate(now);

        // Assert – the next trigger should be the start of the following day (midnight UTC)
        Instant expected = Instant.parse("2023-03-16T00:00:00Z");
        assertEquals(expected, nextTrigger);
    }
}
