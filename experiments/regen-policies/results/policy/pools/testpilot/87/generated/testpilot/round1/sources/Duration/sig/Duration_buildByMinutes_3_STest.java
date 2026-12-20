package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByMinutes_3_STest {

    @Test
    public void testBuildByMinutes() {
        // Test a typical positive value
        double minutes = 2.5;
        Duration duration = Duration.buildByMinutes(minutes);
        long expectedMillis = (long) (minutes * 60 * 1000);
        assertEquals("Milliseconds should match minutes converted to ms", expectedMillis, duration.getMilliseconds());

        // Test zero minutes
        Duration zeroDuration = Duration.buildByMinutes(0.0);
        assertEquals("Zero minutes should result in zero milliseconds", 0L, zeroDuration.getMilliseconds());

        // Test a negative value (should preserve sign)
        double negativeMinutes = -1.75;
        Duration negativeDuration = Duration.buildByMinutes(negativeMinutes);
        long expectedNegativeMillis = (long) (negativeMinutes * 60 * 1000);
        assertEquals("Negative minutes should produce negative milliseconds", expectedNegativeMillis, negativeDuration.getMilliseconds());
    }
}
