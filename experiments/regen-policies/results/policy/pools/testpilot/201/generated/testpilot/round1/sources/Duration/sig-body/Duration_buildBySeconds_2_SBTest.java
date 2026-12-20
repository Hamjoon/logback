package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildBySeconds_2_SBTest {

    @Test
    public void testBuildBySeconds() {
        // Whole‑second value – should be converted to milliseconds exactly.
        Duration whole = Duration.buildBySeconds(3);
        assertEquals(3000L, whole.getMilliseconds());

        // Fractional seconds – the result is truncated to a long after multiplication.
        Duration fractional = Duration.buildBySeconds(2.9);
        assertEquals(2900L, fractional.getMilliseconds());
    }
}
