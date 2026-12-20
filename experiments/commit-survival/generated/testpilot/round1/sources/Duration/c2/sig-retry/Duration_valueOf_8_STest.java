package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_valueOf_8_STest {

    @Test
    public void testValueOf() {
        // valid inputs – use the formats accepted by Duration.valueOf
        assertEquals(10000L, Duration.valueOf("10 seconds").getMilliseconds());
        assertEquals(5L, Duration.valueOf("5 ms").getMilliseconds());          // space required
        assertEquals(120000L, Duration.valueOf("2 minutes").getMilliseconds());
        assertEquals(3600000L, Duration.valueOf("1 hour").getMilliseconds());
        assertEquals(86400000L, Duration.valueOf("1 day").getMilliseconds()); // space required

        // case‑insensitivity and extra whitespace
        assertEquals(3000L, Duration.valueOf("  3   SECONDS  ").getMilliseconds());

        // zero value – include a unit to satisfy the parser
        assertEquals(0L, Duration.valueOf("0 ms").getMilliseconds());

        // invalid input should throw IllegalArgumentException
        try {
            Duration.valueOf("invalid");
            fail("Expected IllegalArgumentException for invalid duration string");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }
}
