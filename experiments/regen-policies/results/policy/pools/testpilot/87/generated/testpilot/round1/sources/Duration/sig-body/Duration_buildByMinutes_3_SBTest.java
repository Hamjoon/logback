package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByMinutes_3_SBTest {

    @Test
    public void testBuildByMinutes() {
        // Arrange: a value with a fractional part to verify proper rounding/truncation
        double minutes = 2.75; // 2 minutes and 45 seconds
        long expectedMillis = (long) (60000L * minutes); // 2.75 * 60,000 = 165,000 ms

        // Act: build the Duration using the static factory method
        Duration duration = Duration.buildByMinutes(minutes);

        // Assert: the Duration instance is not null and holds the expected millisecond value
        assertNotNull("Duration should not be null", duration);
        assertEquals("Milliseconds should match the minutes conversion",
                     expectedMillis, duration.getMilliseconds());
    }
}
