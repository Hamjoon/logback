package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByMilliseconds_1_SBTest {

    @Test
    public void testBuildByMilliseconds() {
        // typical positive value with fractional part (should be truncated)
        Duration d1 = Duration.buildByMilliseconds(1234.56);
        assertNotNull(d1);
        assertEquals(1234L, d1.getMilliseconds());

        // zero value
        Duration dZero = Duration.buildByMilliseconds(0.0);
        assertNotNull(dZero);
        assertEquals(0L, dZero.getMilliseconds());

        // negative value (fractional part should be truncated toward zero)
        Duration dNeg = Duration.buildByMilliseconds(-10.9);
        assertNotNull(dNeg);
        assertEquals(-10L, dNeg.getMilliseconds());

        // very large double value, close to Long.MAX_VALUE
        double large = 9.223372036854775E18; // approx Long.MAX_VALUE
        Duration dLarge = Duration.buildByMilliseconds(large);
        assertNotNull(dLarge);
        assertEquals((long) large, dLarge.getMilliseconds());
    }
}
