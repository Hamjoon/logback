package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByMilliseconds_1_SBTest {

    @Test
    public void testBuildByMilliseconds() {
        // typical positive value with fractional part – should be truncated
        double positive = 1234.56;
        Duration dPos = Duration.buildByMilliseconds(positive);
        assertNotNull(dPos);
        assertEquals(1234L, dPos.getMilliseconds());

        // zero value – should remain zero
        double zero = 0.0;
        Duration dZero = Duration.buildByMilliseconds(zero);
        assertNotNull(dZero);
        assertEquals(0L, dZero.getMilliseconds());

        // negative value with fractional part – should be truncated toward zero
        double negative = -10.9;
        Duration dNeg = Duration.buildByMilliseconds(negative);
        assertNotNull(dNeg);
        assertEquals(-10L, dNeg.getMilliseconds());
    }
}
