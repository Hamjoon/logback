package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByHours_4_SBTest {

    @Test
    public void testBuildByHours() {
        // 1.5 hours should be 1.5 * 3_600_000 = 5_400_000 milliseconds
        double hours = 1.5;
        Duration duration = Duration.buildByHours(hours);
        long expectedMillis = (long) (3_600_000d * hours);
        assertEquals("Duration for 1.5 hours is incorrect", expectedMillis, duration.getMilliseconds());

        // Zero hours should yield a duration of 0 milliseconds
        Duration zeroDuration = Duration.buildByHours(0);
        assertEquals("Duration for 0 hours should be 0 ms", 0L, zeroDuration.getMilliseconds());

        // Negative hours should be handled correctly (e.g., -2 hours = -7_200_000 ms)
        double negativeHours = -2.0;
        Duration negativeDuration = Duration.buildByHours(negativeHours);
        long expectedNegativeMillis = (long) (3_600_000d * negativeHours);
        assertEquals("Duration for -2 hours is incorrect", expectedNegativeMillis, negativeDuration.getMilliseconds());
    }
}
