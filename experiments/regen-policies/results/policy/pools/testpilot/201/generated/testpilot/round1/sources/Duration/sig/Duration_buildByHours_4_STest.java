package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByHours_4_STest {

    @Test
    public void testBuildByHours() {
        // 1.5 hours = 1 hour + 30 minutes = 5400 seconds = 5,400,000 milliseconds
        Duration d = Duration.buildByHours(1.5);
        assertEquals(5_400_000L, d.getMilliseconds());

        // zero hours should yield zero milliseconds
        Duration dZero = Duration.buildByHours(0);
        assertEquals(0L, dZero.getMilliseconds());

        // negative hours should be handled correctly (e.g., -2 hours = -7,200,000 ms)
        Duration dNeg = Duration.buildByHours(-2);
        assertEquals(-7_200_000L, dNeg.getMilliseconds());
    }
}
