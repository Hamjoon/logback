package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByMilliseconds_1_STest {

    @Test
    public void testBuildByMilliseconds() {
        // whole number value
        Duration d1 = Duration.buildByMilliseconds(5000.0);
        assertNotNull("Duration should not be null", d1);
        assertEquals("Whole number milliseconds should be preserved", 5000L, d1.getMilliseconds());

        // fractional value should be truncated toward zero
        Duration d2 = Duration.buildByMilliseconds(1234.56);
        assertNotNull(d2);
        assertEquals("Fractional milliseconds should be truncated", 1234L, d2.getMilliseconds());

        // negative fractional value should also be truncated toward zero
        Duration d3 = Duration.buildByMilliseconds(-200.99);
        assertNotNull(d3);
        assertEquals("Negative fractional milliseconds should be truncated", -200L, d3.getMilliseconds());

        // zero value
        Duration d4 = Duration.buildByMilliseconds(0.0);
        assertNotNull(d4);
        assertEquals("Zero milliseconds should be represented as 0", 0L, d4.getMilliseconds());
    }
}
