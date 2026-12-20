package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.TimeUnit;

public class Duration_getMilliseconds_7_STest {

    @Test
    public void testGetMilliseconds() {
        // 1 second -> 1000 ms
        Duration oneSecond = new Duration(1, TimeUnit.SECONDS);
        assertEquals(1000L, oneSecond.getMilliseconds());

        // 2 minutes -> 120,000 ms
        Duration twoMinutes = new Duration(2, TimeUnit.MINUTES);
        assertEquals(2L * 60L * 1000L, twoMinutes.getMilliseconds());

        // 500 milliseconds -> 500 ms
        Duration fiveHundredMs = new Duration(500, TimeUnit.MILLISECONDS);
        assertEquals(500L, fiveHundredMs.getMilliseconds());

        // Negative duration: -3 seconds -> -3000 ms
        Duration negativeSeconds = new Duration(-3, TimeUnit.SECONDS);
        assertEquals(-3000L, negativeSeconds.getMilliseconds());

        // Parsing a string representation
        Duration parsed = Duration.parse("3 seconds");
        assertEquals(3000L, parsed.getMilliseconds());
    }
}
