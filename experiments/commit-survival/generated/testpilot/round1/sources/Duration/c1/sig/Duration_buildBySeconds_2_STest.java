package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildBySeconds_2_STest {

    @Test
    public void testBuildBySeconds() {
        // Arrange: a set of representative second values, including a fractional one
        double[] secondsValues = {0.0, 1.0, 2.345, 10.5, 12345.678};

        for (double seconds : secondsValues) {
            // Act: build a Duration from the seconds value
            Duration duration = Duration.buildBySeconds(seconds);

            // Assert: the resulting Duration must not be null
            assertNotNull("Duration should not be null for input: " + seconds, duration);

            // The expected milliseconds are the seconds multiplied by 1000, rounded to the nearest long
            long expectedMillis = Math.round(seconds * 1000L);

            // Verify that the Duration reports the correct millisecond value
            assertEquals(
                "Incorrect milliseconds for input seconds = " + seconds,
                expectedMillis,
                duration.getMilliseconds()
            );
        }
    }
}
