package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_valueOf_8_STest {

    @Test
    public void testValueOf() {
        // basic units
        assertEquals(10L, Duration.valueOf("10 ms").getMilliseconds());
        assertEquals(2000L, Duration.valueOf("2 seconds").getMilliseconds());
        assertEquals(60000L, Duration.valueOf("1 minute").getMilliseconds());
        assertEquals(3600000L, Duration.valueOf("1 hour").getMilliseconds());
        assertEquals(86400000L, Duration.valueOf("1 day").getMilliseconds());

        // whitespace handling and case‑insensitivity
        assertEquals(5000L, Duration.valueOf("  5   S  ").getMilliseconds());

        // zero value (no unit)
        assertEquals(0L, Duration.valueOf("0").getMilliseconds());

        // invalid input must raise an exception
        try {
            Duration.valueOf("invalid");
            fail("Expected IllegalArgumentException for invalid duration string");
        } catch (IllegalArgumentException e) {
            // expected path
        }
    }
}
