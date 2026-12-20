package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildBySeconds_2_SBTest {

    @Test
    public void testBuildBySeconds() {
        // whole‑number seconds
        Duration dWhole = Duration.buildBySeconds(5);
        assertEquals(5_000L, dWhole.getMilliseconds());

        // fractional seconds (truncates toward zero)
        Duration dFraction = Duration.buildBySeconds(2.7);
        assertEquals((long) (1000.0 * 2.7), dFraction.getMilliseconds());

        // zero seconds
        Duration dZero = Duration.buildBySeconds(0);
        assertEquals(0L, dZero.getMilliseconds());

        // negative seconds (also truncates toward zero)
        Duration dNegative = Duration.buildBySeconds(-3.4);
        assertEquals((long) (1000.0 * -3.4), dNegative.getMilliseconds());
    }
}
