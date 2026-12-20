package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_valueOf_8_SBTest {

    @Test
    public void testValueOf() {
        // default unit (milliseconds)
        Duration d1 = Duration.valueOf("123");
        assertEquals(123L, d1.getMilliseconds());

        // seconds
        Duration d2 = Duration.valueOf("2second");
        assertEquals(2_000L, d2.getMilliseconds());

        // minutes with decimal value
        Duration d3 = Duration.valueOf("1.5minute");
        assertEquals((long) (1.5 * 60 * 1_000), d3.getMilliseconds());

        // hours (case‑insensitive)
        Duration d4 = Duration.valueOf("3HOUR");
        assertEquals(3L * 60 * 60 * 1_000, d4.getMilliseconds());

        // days
        Duration d5 = Duration.valueOf("1day");
        assertEquals(24L * 60 * 60 * 1_000, d5.getMilliseconds());

        // invalid format should throw IllegalArgumentException
        try {
            Duration.valueOf("not-a-number");
            fail("Expected IllegalArgumentException for malformed input");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // unknown unit should also throw IllegalArgumentException (as per current implementation)
        try {
            Duration.valueOf("10foo");
            fail("Expected IllegalArgumentException for unknown unit");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
