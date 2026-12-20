package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildBySeconds_2_STest {

    @Test
    public void testBuildBySeconds() {
        // Typical positive value
        Duration d1 = Duration.buildBySeconds(2.5);
        assertEquals("2.5 seconds should be 2500 milliseconds", 2500L, d1.getMilliseconds());

        // Zero value
        Duration dZero = Duration.buildBySeconds(0.0);
        assertEquals("Zero seconds should be zero milliseconds", 0L, dZero.getMilliseconds());

        // Negative value (should preserve sign)
        Duration dNeg = Duration.buildBySeconds(-1.2);
        assertEquals("-1.2 seconds should be -1200 milliseconds", -1200L, dNeg.getMilliseconds());
    }
}
