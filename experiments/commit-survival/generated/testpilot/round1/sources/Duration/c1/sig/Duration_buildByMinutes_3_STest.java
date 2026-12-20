package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByMinutes_3_STest {

    @Test
    public void testBuildByMinutes() {
        // 1.5 minutes -> 90,000 milliseconds
        Duration d = Duration.buildByMinutes(1.5);
        long expectedMs = (long) (1.5 * 60 * 1000);
        assertEquals("Milliseconds for 1.5 minutes", expectedMs, d.getMilliseconds());

        // 0 minutes -> 0 milliseconds
        Duration zero = Duration.buildByMinutes(0);
        assertEquals("Milliseconds for 0 minutes", 0L, zero.getMilliseconds());

        // -1 minute -> -60,000 milliseconds (negative values should be preserved)
        Duration negative = Duration.buildByMinutes(-1);
        assertEquals("Milliseconds for -1 minute", -60_000L, negative.getMilliseconds());
    }
}
