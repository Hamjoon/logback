package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_getMilliseconds_7_SBTest {

    @Test
    public void testGetMilliseconds() {
        // Expected total in milliseconds: 1 minute + 2 seconds + 500 ms
        long expected = 60_000L + 2_000L + 500L; // 62,500 ms

        // Create a Duration instance with the expected total milliseconds
        Duration duration = new Duration(expected);

        // Verify that getMilliseconds returns the correct total
        assertEquals("Duration should correctly return the total milliseconds it was constructed with",
                     expected, duration.getMilliseconds());
    }
}
