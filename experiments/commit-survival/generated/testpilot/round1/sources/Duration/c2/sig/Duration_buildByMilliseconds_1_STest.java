package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByMilliseconds_1_STest {

    @Test
    public void testBuildByMilliseconds() {
        // Positive whole‑number milliseconds
        Duration pos = Duration.buildByMilliseconds(1500.0);
        assertEquals("Milliseconds value should match the input", 1500L, pos.getMilliseconds());
        assertEquals("Stored double value should match the input", 1500.0, pos.getValue(), 0.0);
        assertEquals("Unit string should be 'ms'", "ms", pos.getUnitStr());

        // Positive fractional milliseconds – the internal long representation should be truncated
        Duration frac = Duration.buildByMilliseconds(1234.9);
        assertEquals("Milliseconds should be truncated to the floor of the double value", 1234L, frac.getMilliseconds());
        assertEquals("Stored double value should retain the fractional part", 1234.9, frac.getValue(), 0.0);
        assertEquals("Unit string should still be 'ms'", "ms", frac.getUnitStr());

        // Negative milliseconds
        Duration neg = Duration.buildByMilliseconds(-250.0);
        assertEquals("Negative milliseconds should be preserved", -250L, neg.getMilliseconds());
        assertEquals("Stored double value should be negative", -250.0, neg.getValue(), 0.0);
        assertEquals("Unit string should be 'ms' even for negative values", "ms", neg.getUnitStr());
    }
}
