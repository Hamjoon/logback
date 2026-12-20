package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByMilliseconds_1_STest {

    @Test
    public void testBuildByMilliseconds() {
        // typical positive value with fractional part
        Duration d1 = Duration.buildByMilliseconds(1234.5);
        // getMilliseconds() returns a long, truncating the fractional part
        assertEquals(1234L, d1.getMilliseconds());

        // zero value
        Duration dZero = Duration.buildByMilliseconds(0.0);
        assertEquals(0L, dZero.getMilliseconds());

        // negative value
        Duration dNeg = Duration.buildByMilliseconds(-500.9);
        // fractional part is truncated toward zero
        assertEquals(-500L, dNeg.getMilliseconds());

        // large value to ensure no overflow or rounding issues
        Duration dLarge = Duration.buildByMilliseconds(9_223_372_036_854.775);
        // the method should truncate, not round
        assertEquals(9_223_372_036_854L, dLarge.getMilliseconds());
    }
}
