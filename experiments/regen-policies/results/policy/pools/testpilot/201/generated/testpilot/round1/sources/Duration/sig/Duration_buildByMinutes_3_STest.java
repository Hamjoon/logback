package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByMinutes_3_STest {

    @Test
    public void testBuildByMinutes() {
        // 1.5 minutes = 90 seconds = 90,000 milliseconds
        Duration d = Duration.buildByMinutes(1.5);
        assertEquals(90_000L, d.getMilliseconds());

        // zero minutes should yield zero milliseconds
        Duration dZero = Duration.buildByMinutes(0);
        assertEquals(0L, dZero.getMilliseconds());

        // negative minutes should be handled correctly (e.g., -2 minutes = -120,000 ms)
        Duration dNeg = Duration.buildByMinutes(-2);
        assertEquals(-120_000L, dNeg.getMilliseconds());
    }
}
