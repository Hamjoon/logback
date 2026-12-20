package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_valueOf_8_STest {

    @Test
    public void testValueOf() {
        // valid inputs
        assertEquals(10000L, Duration.valueOf("10 seconds").getMilliseconds());
        assertEquals(5L, Duration.valueOf("5ms").getMilliseconds());
        assertEquals(120000L, Duration.valueOf("2 minutes").getMilliseconds());
        assertEquals(3600000L, Duration.valueOf("1 hour").getMilliseconds());
        assertEquals(86400000L, Duration.valueOf("1d").getMilliseconds());

        // case‑insensitivity and extra whitespace
        assertEquals(3000L, Duration.valueOf("  3   SECONDS  ").getMilliseconds());

        // zero value
        assertEquals(0L, Duration.valueOf("0").getMilliseconds());

        // invalid input should throw IllegalArgumentException
        try {
            Duration.valueOf("invalid");
            fail("Expected IllegalArgumentException for invalid duration string");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }
}
