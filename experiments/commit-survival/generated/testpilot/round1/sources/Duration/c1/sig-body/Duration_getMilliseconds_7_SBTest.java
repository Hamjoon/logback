package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_getMilliseconds_7_SBTest {

    @Test
    public void testGetMilliseconds() {
        // Create a fresh Duration instance
        Duration duration = new Duration();

        // Set a combination of time units
        duration.setDays(0);
        duration.setHours(0);
        duration.setMinutes(1);      // 1 minute = 60,000 ms
        duration.setSeconds(2);      // 2 seconds = 2,000 ms
        duration.setMilliseconds(500); // 500 ms

        // Expected total in milliseconds
        long expected = 60_000L + 2_000L + 500L; // 62,500 ms

        // Verify that getMilliseconds returns the correct total
        assertEquals("Duration should correctly sum all time components into milliseconds",
                     expected, duration.getMilliseconds());
    }
}
