package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByMilliseconds_1_STest {

    @Test
    public void testBuildByMilliseconds() {
        // whole number value – should be represented exactly
        Duration whole = Duration.buildByMilliseconds(2000.0);
        assertEquals(2000L, whole.getMilliseconds());

        // negative value – should preserve sign
        Duration negative = Duration.buildByMilliseconds(-500.0);
        assertEquals(-500L, negative.getMilliseconds());

        // fractional value – implementation may truncate or round,
        // but the resulting milliseconds must be within 1 ms of the input
        Duration fractional = Duration.buildByMilliseconds(1234.9);
        assertTrue(Math.abs(fractional.getMilliseconds() - 1234.9) < 1.0);
    }
}
