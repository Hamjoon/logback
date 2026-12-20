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
        // 0 milliseconds
        Duration zero = new Duration(0, TimeUnit.MILLISECONDS);
        assertEquals("Zero duration should be 0 ms", 0L, zero.getMilliseconds());

        // 1 second = 1000 ms
        Duration oneSecond = new Duration(1, TimeUnit.SECONDS);
        assertEquals("1 second should be 1000 ms", 1000L, oneSecond.getMilliseconds());

        // 2 minutes = 120 000 ms
        Duration twoMinutes = new Duration(2, TimeUnit.MINUTES);
        assertEquals("2 minutes should be 120000 ms", 120_000L, twoMinutes.getMilliseconds());

        // 3 hours = 10 800 000 ms
        Duration threeHours = new Duration(3, TimeUnit.HOURS);
        assertEquals("3 hours should be 10800000 ms", 10_800_000L, threeHours.getMilliseconds());

        // 1 day = 86 400 000 ms
        Duration oneDay = new Duration(1, TimeUnit.DAYS);
        assertEquals("1 day should be 86400000 ms", 86_400_000L, oneDay.getMilliseconds());

        // Negative duration
        Duration negative = new Duration(-5, TimeUnit.SECONDS);
        assertEquals("Negative 5 seconds should be -5000 ms", -5_000L, negative.getMilliseconds());
    }
}
