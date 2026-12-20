package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByHours_4_SBTest {

    @Test
    public void testBuildByHours() {
        // 1 hour = 3_600_000 milliseconds
        // 1.5 hours = 5_400_000 milliseconds
        Duration d = Duration.buildByHours(1.5);
        assertEquals("Duration for 1.5 hours should be 5,400,000 ms", 5_400_000L, d.getMilliseconds());

        // Zero hours should yield zero milliseconds
        Duration zero = Duration.buildByHours(0.0);
        assertEquals("Duration for 0 hours should be 0 ms", 0L, zero.getMilliseconds());

        // Negative value should be handled correctly (converted to negative milliseconds)
        Duration negative = Duration.buildByHours(-2.0);
        assertEquals("Duration for -2 hours should be -7,200,000 ms", -7_200_000L, negative.getMilliseconds());
    }
}
