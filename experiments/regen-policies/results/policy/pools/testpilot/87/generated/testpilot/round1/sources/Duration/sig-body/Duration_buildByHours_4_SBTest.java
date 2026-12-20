package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByHours_4_SBTest {

    @Test
    public void testBuildByHours() {
        // 1.5 hours = 1.5 * 3_600_000 ms = 5_400_000 ms
        Duration d = Duration.buildByHours(1.5);
        assertNotNull("Duration should not be null", d);
        assertEquals("Milliseconds should match 1.5 hours", 5_400_000L, d.getMilliseconds());

        // Verify truncation behavior: 2.999 hours -> (long)(2.999 * 3_600_000) = 10_796_400 ms
        Duration d2 = Duration.buildByHours(2.999);
        long expected = (long) (Duration.HOURS_COEFFICIENT * 2.999);
        assertEquals("Milliseconds should be truncated correctly for fractional hours", expected, d2.getMilliseconds());
    }
}
