package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByDays_5_SBTest {

    @Test
    public void testBuildByDays() {
        // 1 day = 86_400_000 milliseconds
        Duration oneDay = Duration.buildByDays(1.0);
        assertEquals(86_400_000L, oneDay.getMilliseconds());

        // 0.5 day = 43_200_000 milliseconds
        Duration halfDay = Duration.buildByDays(0.5);
        assertEquals(43_200_000L, halfDay.getMilliseconds());

        // 0 day = 0 milliseconds
        Duration zeroDay = Duration.buildByDays(0.0);
        assertEquals(0L, zeroDay.getMilliseconds());

        // Negative value should be handled correctly (e.g., -2 days)
        Duration negativeTwoDays = Duration.buildByDays(-2.0);
        assertEquals(-172_800_000L, negativeTwoDays.getMilliseconds());
    }
}
