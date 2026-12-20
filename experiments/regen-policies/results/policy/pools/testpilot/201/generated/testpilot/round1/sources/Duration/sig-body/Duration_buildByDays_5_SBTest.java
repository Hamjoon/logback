package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByDays_5_SBTest {

    @Test
    public void testBuildByDays() {
        // 0 days should yield 0 milliseconds
        Duration zero = Duration.buildByDays(0.0);
        assertEquals("0 days should be 0 ms", 0L, zero.getMilliseconds());

        // 1 day = 24 * 60 * 60 * 1000 = 86_400_000 ms
        Duration one = Duration.buildByDays(1.0);
        assertEquals("1 day should be 86,400,000 ms", 86_400_000L, one.getMilliseconds());

        // 1.5 days = 1.5 * 86_400_000 = 129_600_000 ms
        Duration oneAndHalf = Duration.buildByDays(1.5);
        assertEquals("1.5 days should be 129,600,000 ms", 129_600_000L, oneAndHalf.getMilliseconds());

        // Negative days should be handled correctly (resulting in negative milliseconds)
        Duration negative = Duration.buildByDays(-2.0);
        assertEquals("-2 days should be -172,800,000 ms", -172_800_000L, negative.getMilliseconds());
    }
}
