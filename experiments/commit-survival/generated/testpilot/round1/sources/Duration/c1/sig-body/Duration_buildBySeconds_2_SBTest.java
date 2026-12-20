package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildBySeconds_2_SBTest {

    @Test
    public void testBuildBySeconds() {
        // typical positive value – check truncation of fractional milliseconds
        double seconds = 2.7;
        Duration d = Duration.buildBySeconds(seconds);
        long expectedMs = (long) (1000L * seconds);
        assertEquals("Milliseconds should be truncated correctly", expectedMs, d.getMilliseconds());

        // zero value
        Duration dZero = Duration.buildBySeconds(0.0);
        assertEquals("Zero seconds must result in zero milliseconds", 0L, dZero.getMilliseconds());

        // negative value – ensure sign is preserved and truncation works
        double negativeSeconds = -1.2;
        Duration dNeg = Duration.buildBySeconds(negativeSeconds);
        long expectedNegMs = (long) (1000L * negativeSeconds);
        assertEquals("Negative seconds must be converted correctly", expectedNegMs, dNeg.getMilliseconds());
    }
}
