package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildUnbounded_6_SBTest {

    @Test
    public void testBuildUnbounded() {
        // Invoke the method under test
        Duration duration = Duration.buildUnbounded();

        // Verify that a non‑null Duration instance is returned
        assertNotNull("Duration should not be null", duration);

        // Verify that the internal value corresponds to Long.MAX_VALUE.
        // The public API exposes this via getMilliseconds().
        long millis = duration.getMilliseconds();
        assertEquals("Unbounded duration should have Long.MAX_VALUE milliseconds",
                     Long.MAX_VALUE, millis);
    }
}
