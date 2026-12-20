package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByMinutes_3_SBTest {

    @Test
    public void testBuildByMinutes() {
        // typical fractional minutes
        Duration d1 = Duration.buildByMinutes(1.5);
        assertEquals(90000L, d1.getMilliseconds());

        // zero minutes
        Duration d0 = Duration.buildByMinutes(0);
        assertEquals(0L, d0.getMilliseconds());

        // negative minutes
        Duration dNeg = Duration.buildByMinutes(-2);
        assertEquals(-120000L, dNeg.getMilliseconds());

        // rounding/truncation behavior (double to long cast truncates)
        Duration dRound = Duration.buildByMinutes(1.9999);
        assertEquals(119994L, dRound.getMilliseconds());
    }
}
