package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

public class RollingCalendar_getNextTriggeringDate_8_STest {

    @Test
    public void testGetNextTriggeringDate() {
        // Arrange – create a RollingCalendar that rolls daily at UTC midnight
        RollingCalendar rc = new RollingCalendar();
        rc.setContext(new ContextBase());
        rc.setDatePattern("yyyy-MM-dd");               // daily pattern → TOP_OF_DAY
        rc.setTimeZone(TimeZone.getTimeZone("UTC"));   // make the calculation deterministic
        rc.start();                                    // computes the periodicity type

        // Act – ask for the next triggering instant after a known instant
        Instant now = Instant.parse("2023-03-15T10:30:45Z");
        Instant nextTrigger = rc.getNextTriggeringDate(now);

        // Assert – the next trigger should be the start of the following day (midnight UTC)
        Instant expected = Instant.parse("2023-03-16T00:00:00Z");
        assertEquals(expected, nextTrigger);
    }
}
