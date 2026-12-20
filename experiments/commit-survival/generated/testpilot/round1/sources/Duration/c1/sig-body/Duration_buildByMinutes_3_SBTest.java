package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByMinutes_3_SBTest {

    @Test
    public void testBuildByMinutes() {
        // whole minutes
        Duration dWhole = Duration.buildByMinutes(3);
        assertEquals(3L * 60_000L, dWhole.getMilliseconds());

        // fractional minutes
        Duration dFraction = Duration.buildByMinutes(2.5);
        assertEquals((long) (2.5 * 60_000L), dFraction.getMilliseconds());

        // zero minutes
        Duration dZero = Duration.buildByMinutes(0);
        assertEquals(0L, dZero.getMilliseconds());

        // negative minutes
        Duration dNegative = Duration.buildByMinutes(-1);
        assertEquals(-1L * 60_000L, dNegative.getMilliseconds());
    }
}
