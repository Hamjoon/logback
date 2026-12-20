package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildUnbounded_6_SBTest {

    @Test
    public void testBuildUnbounded() {
        // Exercise the static factory method
        Duration unbounded = Duration.buildUnbounded();

        // Verify that a non‑null instance is returned
        assertNotNull("buildUnbounded() should not return null", unbounded);

        // Verify that the internal value corresponds to Long.MAX_VALUE.
        // Duration exposes its value via getMilliseconds() in Logback.
        long millis = unbounded.getMilliseconds();
        assertEquals("Unbounded duration should have Long.MAX_VALUE milliseconds",
                     Long.MAX_VALUE, millis);
    }
}
