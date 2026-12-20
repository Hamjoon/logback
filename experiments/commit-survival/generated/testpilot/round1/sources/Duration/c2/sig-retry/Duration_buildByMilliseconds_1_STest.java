package ch.qos.logback.core.util;

import org.junit.Test;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;

public class Duration_buildByMilliseconds_1_STest {

    @Test
    public void testBuildByMilliseconds() {
        // Positive whole‑number milliseconds
        Duration pos = Duration.buildByMilliseconds(1500.0);
        assertEquals("Milliseconds value should match the input", 1500L, pos.getMilliseconds());
        assertEquals("Unit should be MILLISECONDS", TimeUnit.MILLISECONDS, pos.getUnit());

        // Positive fractional milliseconds – the internal long representation should be truncated
        Duration frac = Duration.buildByMilliseconds(1234.9);
        assertEquals("Milliseconds should be truncated to the floor of the double value", 1234L, frac.getMilliseconds());
        assertEquals("Unit should still be MILLISECONDS", TimeUnit.MILLISECONDS, frac.getUnit());

        // Negative milliseconds
        Duration neg = Duration.buildByMilliseconds(-250.0);
        assertEquals("Negative milliseconds should be preserved", -250L, neg.getMilliseconds());
        assertEquals("Unit should be MILLISECONDS even for negative values", TimeUnit.MILLISECONDS, neg.getUnit());
    }
}
