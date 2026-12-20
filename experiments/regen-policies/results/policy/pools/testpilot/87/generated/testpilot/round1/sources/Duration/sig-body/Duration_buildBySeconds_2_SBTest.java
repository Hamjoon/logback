package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildBySeconds_2_SBTest {

    @Test
    public void testBuildBySeconds() {
        // typical positive value
        double seconds = 1.234;
        Duration d = Duration.buildBySeconds(seconds);
        long expected = (long) (1000.0 * seconds);
        assertEquals("Duration for 1.234 seconds should be 1234 ms", expected, d.getMilliseconds());

        // zero value
        Duration dZero = Duration.buildBySeconds(0.0);
        assertEquals("Duration for 0 seconds should be 0 ms", 0L, dZero.getMilliseconds());

        // negative value
        double negativeSeconds = -2.5;
        Duration dNeg = Duration.buildBySeconds(negativeSeconds);
        long expectedNeg = (long) (1000.0 * negativeSeconds);
        assertEquals("Duration for -2.5 seconds should be -2500 ms", expectedNeg, dNeg.getMilliseconds());
    }
}
