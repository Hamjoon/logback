package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_valueOf_8_STest {

    @Test
    public void testValueOf() {
        // basic units – Logback's Duration parser expects the unit to be attached directly
        // to the numeric value (e.g. "10ms", "2s", "1m", "1h", "1d").
        assertEquals(10L, Duration.valueOf("10ms").getMilliseconds());
        assertEquals(2000L, Duration.valueOf("2s").getMilliseconds());
        assertEquals(60000L, Duration.valueOf("1m").getMilliseconds());
        assertEquals(3600000L, Duration.valueOf("1h").getMilliseconds());
        assertEquals(86400000L, Duration.valueOf("1d").getMilliseconds());

        // whitespace handling (leading/trailing) and case‑insensitivity
        assertEquals(5000L, Duration.valueOf("  5S  ").getMilliseconds());

        // zero value (no unit) – this is a special case handled by Duration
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
