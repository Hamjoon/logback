package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_getMilliseconds_7_SBTest {

    @Test
    public void testGetMilliseconds() {
        // Direct construction with milliseconds
        Duration d1 = new Duration(1_500L);
        assertEquals(1_500L, d1.getMilliseconds());

        // Using seconds setter (2 seconds = 2000 ms)
        Duration d2 = new Duration();
        d2.setSeconds(2);
        assertEquals(2_000L, d2.getMilliseconds());

        // Using minutes setter (1 minute = 60 000 ms)
        Duration d3 = new Duration();
        d3.setMinutes(1);
        assertEquals(60_000L, d3.getMilliseconds());

        // Using hours setter (1 hour = 3 600 000 ms)
        Duration d4 = new Duration();
        d4.setHours(1);
        assertEquals(3_600_000L, d4.getMilliseconds());

        // Using days setter (1 day = 86 400 000 ms)
        Duration d5 = new Duration();
        d5.setDays(1);
        assertEquals(86_400_000L, d5.getMilliseconds());
    }
}
