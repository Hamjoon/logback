package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_getMilliseconds_7_STest {

    @Test
    public void testGetMilliseconds() {
        // 1 second -> 1000 ms
        Duration oneSecond = new Duration(1000L);
        assertEquals(1000L, oneSecond.getMilliseconds());

        // 2 minutes -> 120,000 ms
        Duration twoMinutes = new Duration(2L * 60L * 1000L);
        assertEquals(2L * 60L * 1000L, twoMinutes.getMilliseconds());

        // 500 milliseconds -> 500 ms
        Duration fiveHundredMs = new Duration(500L);
        assertEquals(500L, fiveHundredMs.getMilliseconds());

        // Negative duration: -3 seconds -> -3000 ms
        Duration negativeSeconds = new Duration(-3000L);
        assertEquals(-3000L, negativeSeconds.getMilliseconds());
    }
}
