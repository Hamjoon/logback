package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_getMilliseconds_7_SBTest {

    @Test
    public void testGetMilliseconds() {
        // Direct construction with milliseconds
        Duration d1 = new Duration(1_500L);
        assertEquals(1_500L, d1.getMilliseconds());

        // 2 seconds = 2_000 ms
        Duration d2 = new Duration(2_000L);
        assertEquals(2_000L, d2.getMilliseconds());

        // 1 minute = 60_000 ms
        Duration d3 = new Duration(60_000L);
        assertEquals(60_000L, d3.getMilliseconds());

        // 1 hour = 3_600_000 ms
        Duration d4 = new Duration(3_600_000L);
        assertEquals(3_600_000L, d4.getMilliseconds());

        // 1 day = 86_400_000 ms
        Duration d5 = new Duration(86_400_000L);
        assertEquals(86_400_000L, d5.getMilliseconds());
    }
}
