package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByMinutes_3_SBTest {

    @Test
    public void testBuildByMinutes() {
        // whole number of minutes
        Duration whole = Duration.buildByMinutes(2.0);
        assertEquals(120_000L, whole.getMilliseconds());

        // fractional minutes (should be truncated after multiplication)
        Duration fractional = Duration.buildByMinutes(1.5);
        assertEquals(90_000L, fractional.getMilliseconds());

        // zero minutes
        Duration zero = Duration.buildByMinutes(0.0);
        assertEquals(0L, zero.getMilliseconds());

        // negative minutes
        Duration negative = Duration.buildByMinutes(-1.0);
        assertEquals(-60_000L, negative.getMilliseconds());
    }
}
