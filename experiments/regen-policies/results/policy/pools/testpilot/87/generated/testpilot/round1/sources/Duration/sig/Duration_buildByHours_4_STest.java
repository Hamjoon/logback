package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByHours_4_STest {

    @Test
    public void testBuildByHours() {
        // typical fractional hour
        double hours = 1.5; // 1 hour 30 minutes
        Duration d = Duration.buildByHours(hours);
        assertNotNull("Duration should not be null", d);
        long expected = (long) (hours * 60 * 60 * 1000);
        assertEquals("Incorrect milliseconds for 1.5 hours", expected, d.getMilliseconds());

        // zero hour
        Duration dZero = Duration.buildByHours(0);
        assertEquals("Zero hours should yield zero milliseconds", 0L, dZero.getMilliseconds());

        // negative hour
        Duration dNeg = Duration.buildByHours(-2);
        long expectedNeg = -2L * 60 * 60 * 1000;
        assertEquals("Negative hours should be converted correctly", expectedNeg, dNeg.getMilliseconds());
    }
}
