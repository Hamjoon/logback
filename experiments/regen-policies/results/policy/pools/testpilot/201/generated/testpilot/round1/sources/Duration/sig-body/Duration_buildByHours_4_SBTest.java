// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByHours_4_SBTest {

    @Test
    public void testBuildByHours() {
        // zero hours
        Duration dZero = Duration.buildByHours(0);
        assertEquals(0L, dZero.getMilliseconds());

        // positive integer hours
        Duration dInt = Duration.buildByHours(2);
        assertEquals(2L * 60 * 60 * 1000, dInt.getMilliseconds());

        // fractional hours
        double fractional = 1.75; // 1 hour 45 minutes
        Duration dFractional = Duration.buildByHours(fractional);
        assertEquals((long) (fractional * 60 * 60 * 1000), dFractional.getMilliseconds());

        // negative hours
        double negative = -3.2;
        Duration dNegative = Duration.buildByHours(negative);
        assertEquals((long) (negative * 60 * 60 * 1000), dNegative.getMilliseconds());

        // large value
        double large = 1_000_000; // one million hours
        Duration dLarge = Duration.buildByHours(large);
        assertEquals((long) (large * 60 * 60 * 1000), dLarge.getMilliseconds());
    }
}
