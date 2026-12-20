package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Duration_valueOf_8_SBTest {

    @Test
    public void testValueOf() {
        // No unit defaults to milliseconds
        assertEquals(10L, Duration.valueOf("10").getMilliseconds());

        // Millisecond unit (case‑insensitive)
        assertEquals(5L, Duration.valueOf("5 milli").getMilliseconds());
        assertEquals(5L, Duration.valueOf("5 MILLISECOND").getMilliseconds());

        // Seconds
        assertEquals(1000L, Duration.valueOf("1 second").getMilliseconds());
        assertEquals(2500L, Duration.valueOf("2.5 second").getMilliseconds());

        // Minutes
        assertEquals(150_000L, Duration.valueOf("2.5 minute").getMilliseconds());

        // Hours
        assertEquals(3_600_000L, Duration.valueOf("1 hour").getMilliseconds());

        // Days
        assertEquals(86_400_000L, Duration.valueOf("1 day").getMilliseconds());

        // Invalid format should throw IllegalArgumentException
        try {
            Duration.valueOf("notaduration");
            fail("Expected IllegalArgumentException for malformed input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("notaduration"));
        }
    }
}
