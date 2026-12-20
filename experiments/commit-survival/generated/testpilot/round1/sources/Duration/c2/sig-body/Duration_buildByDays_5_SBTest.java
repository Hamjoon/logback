package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByDays_5_SBTest {

    @Test
    public void testBuildByDays() {
        // Test a non‑trivial fractional number of days
        double days = 2.75; // 2 days + 18 hours
        Duration duration = Duration.buildByDays(days);
        long millisPerDay = 24L * 60 * 60 * 1000; // 86,400,000 ms in a day
        long expectedMillis = (long) (days * millisPerDay);
        assertEquals("Duration built from days should match expected milliseconds",
                     expectedMillis, duration.getMilliseconds());

        // Test the edge case of zero days
        Duration zeroDuration = Duration.buildByDays(0.0);
        assertEquals("Zero days should produce a duration of 0 ms",
                     0L, zeroDuration.getMilliseconds());
    }
}
