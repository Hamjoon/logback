package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class RollingCalendar_getEndOfNextNthPeriod_7_SBTest {

    @Test
    public void testGetEndOfNextNthPeriod() {
        // Arrange: a RollingCalendar configured for daily rolling, using UTC to make the test deterministic
        RollingCalendar rc = new RollingCalendar(new ContextAwareBase(), "'.'yyyy-MM-dd");
        rc.setTimeZone(TimeZone.getTimeZone("UTC"));

        // An arbitrary instant during the day
        Instant input = Instant.parse("2023-03-15T10:15:30Z");
        // The expected end of the *next* daily period is midnight of the following day
        Instant expected = Instant.parse("2023-03-16T00:00:00Z");

        // Act: ask for the end of the next 1 period
        Instant actual = rc.getEndOfNextNthPeriod(input, 1);

        // Assert: the calculated instant matches the expected instant
        assertEquals("The end of the next daily period should be midnight UTC of the following day",
                expected, actual);
    }
}
