package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.TimeUnit;

public class Duration_getMilliseconds_7_STest {

    @Test
    public void testGetMilliseconds() {
        // 1 second should be 1000 milliseconds
        Duration d1 = new Duration(1, TimeUnit.SECONDS);
        assertEquals(1000L, d1.getMilliseconds());

        // 2 minutes should be 2 * 60 * 1000 milliseconds
        Duration d2 = new Duration(2, TimeUnit.MINUTES);
        assertEquals(2L * 60 * 1000, d2.getMilliseconds());

        // 500 milliseconds should remain unchanged
        Duration d3 = new Duration(500, TimeUnit.MILLISECONDS);
        assertEquals(500L, d3.getMilliseconds());
    }
}
