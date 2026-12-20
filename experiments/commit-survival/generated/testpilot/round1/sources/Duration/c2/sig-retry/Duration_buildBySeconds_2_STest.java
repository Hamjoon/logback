package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildBySeconds_2_STest {

    @Test
    public void testBuildBySeconds() {
        // Arrange: a value with a fractional part to verify conversion to milliseconds
        double seconds = 2.75; // 2 seconds and 750 milliseconds

        // Act: build a Duration from the seconds value
        Duration duration = Duration.buildBySeconds(seconds);

        // Assert: the returned Duration is not null
        assertNotNull("Duration should not be null", duration);

        // Assert: the milliseconds value is the seconds value multiplied by 1000, rounded to the nearest long
        long expectedMillis = Math.round(seconds * 1000);
        assertEquals("Milliseconds should be seconds * 1000", expectedMillis, duration.getMilliseconds());

        // Assert: the seconds derived from the stored milliseconds matches the input (within a small delta)
        double actualSeconds = duration.getMilliseconds() / 1000.0;
        assertEquals("Seconds derived from milliseconds should match the input", seconds, actualSeconds, 1e-9);
    }
}
