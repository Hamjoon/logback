package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByHours_4_STest {

    @Test
    public void testBuildByHours() {
        // Positive fractional hours
        Duration d1 = Duration.buildByHours(1.5);
        assertEquals(5400000L, d1.getMilliseconds());

        // Zero hours
        Duration dZero = Duration.buildByHours(0);
        assertEquals(0L, dZero.getMilliseconds());

        // Negative whole hours
        Duration dNeg = Duration.buildByHours(-2);
        assertEquals(-7200000L, dNeg.getMilliseconds());
    }
}
