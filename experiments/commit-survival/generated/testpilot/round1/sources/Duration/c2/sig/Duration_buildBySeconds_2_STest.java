package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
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
        // Assert: the seconds value is stored correctly (allowing a tiny delta for floating‑point precision)
        assertEquals("Seconds value should match the input", seconds, duration.getSeconds(), 1e-9);
        // Assert: the milliseconds value is the seconds value multiplied by 1000, rounded to the nearest long
        long expectedMillis = (long) Math.round(seconds * 1000);
        assertEquals("Milliseconds should be seconds * 1000", expectedMillis, duration.getMilliseconds());
    }
}
