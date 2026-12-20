package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link Duration#getMilliseconds()}.
 */
public class Duration_getMilliseconds_7_SBTest {

    @Test
    public void testGetMilliseconds() {
        // 1. Zero duration
        Duration zero = new Duration(0, TimeUnit.MILLISECONDS);
        assertEquals("Zero duration should return 0 ms", 0L, zero.getMilliseconds());

        // 2. Positive duration in seconds
        Duration fiveSeconds = new Duration(5, TimeUnit.SECONDS);
        assertEquals("5 seconds should be 5000 ms", 5_000L, fiveSeconds.getMilliseconds());

        // 3. Positive duration in minutes
        Duration twoMinutes = new Duration(2, TimeUnit.MINUTES);
        assertEquals("2 minutes should be 120000 ms", 120_000L, twoMinutes.getMilliseconds());

        // 4. Duration with nanosecond precision (should be truncated to ms)
        Duration nanos = new Duration(1_500_000, TimeUnit.NANOSECONDS); // 1.5 ms
        assertEquals("1,500,000 ns should be truncated to 1 ms", 1L, nanos.getMilliseconds());

        // 5. Negative duration
        Duration negative = new Duration(-3, TimeUnit.SECONDS);
        assertEquals("Negative duration should preserve sign", -3_000L, negative.getMilliseconds());
    }
}
