package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildUnbounded_6_SBTest {

    @Test
    public void testBuildUnbounded() {
        // Exercise the static factory method
        Duration duration = Duration.buildUnbounded();

        // Verify that a non‑null instance is returned
        assertNotNull("Duration.buildUnbounded() should not return null", duration);

        // Verify that the internal value corresponds to Long.MAX_VALUE
        // The public API of Duration exposes this via getMilliseconds()
        assertEquals("Unbounded Duration should have Long.MAX_VALUE milliseconds",
                Long.MAX_VALUE, duration.getMilliseconds());

        // The original test used a non‑existent isInfinite() method.
        // Instead we rely on the getMilliseconds() check above, which
        // already confirms the unbounded nature of the Duration.
    }
}
