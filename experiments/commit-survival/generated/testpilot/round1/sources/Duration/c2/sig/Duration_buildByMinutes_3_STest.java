package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByMinutes_3_STest {

    @Test
    public void testBuildByMinutes() {
        // whole minutes
        Duration whole = Duration.buildByMinutes(2);
        assertEquals(2L * 60 * 1000, whole.getMilliseconds());

        // fractional minutes
        Duration fractional = Duration.buildByMinutes(1.5);
        assertEquals((long) (1.5 * 60 * 1000), fractional.getMilliseconds());

        // zero minutes
        Duration zero = Duration.buildByMinutes(0);
        assertEquals(0L, zero.getMilliseconds());

        // negative minutes
        Duration negative = Duration.buildByMinutes(-0.25);
        assertEquals((long) (-0.25 * 60 * 1000), negative.getMilliseconds());
    }
}
