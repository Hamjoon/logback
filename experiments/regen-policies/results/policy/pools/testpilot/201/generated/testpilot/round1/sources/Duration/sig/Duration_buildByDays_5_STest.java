package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByDays_5_STest {

    @Test
    public void testBuildByDays() {
        // Test a typical fractional number of days
        double days = 2.5;
        Duration duration = Duration.buildByDays(days);
        long expectedMillis = (long) (days * 24 * 60 * 60 * 1000);
        assertEquals("Milliseconds should match days converted to ms", expectedMillis, duration.getMilliseconds());

        // Test zero days
        Duration zeroDuration = Duration.buildByDays(0.0);
        assertEquals("Zero days must result in zero milliseconds", 0L, zeroDuration.getMilliseconds());

        // Test negative days
        double negativeDays = -1.75;
        Duration negativeDuration = Duration.buildByDays(negativeDays);
        long expectedNegativeMillis = (long) (negativeDays * 24 * 60 * 60 * 1000);
        assertEquals("Negative days must be converted correctly", expectedNegativeMillis, negativeDuration.getMilliseconds());
    }
}
