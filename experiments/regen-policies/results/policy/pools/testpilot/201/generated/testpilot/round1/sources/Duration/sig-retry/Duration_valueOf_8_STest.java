package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_valueOf_8_STest {

    @Test
    public void testValueOf() {
        // simple millisecond parsing (space required by the current Duration implementation)
        assertEquals(10L, Duration.valueOf("10 ms").getMilliseconds());

        // seconds (with and without whitespace)
        assertEquals(2_000L, Duration.valueOf("2 s").getMilliseconds());
        assertEquals(2_000L, Duration.valueOf(" 2  s ").getMilliseconds());

        // minutes (full word)
        assertEquals(3L * 60 * 1_000, Duration.valueOf("3 minutes").getMilliseconds());

        // hours (short form)
        assertEquals(1L * 60 * 60 * 1_000, Duration.valueOf("1 h").getMilliseconds());

        // days (mixed case and extra spaces)
        assertEquals(1L * 24 * 60 * 60 * 1_000, Duration.valueOf(" 1   Day ").getMilliseconds());

        // whitespace‑tolerant parsing
        assertEquals(500L, Duration.valueOf(" 500   ms ").getMilliseconds());

        // infinite duration – should map to the constant used by Logback
        Duration infinite = Duration.valueOf("infinite");
        // The exact value is implementation‑specific; we only assert that it is the same
        // instance as the public INFINITE constant if it exists, otherwise that it is the
        // maximum possible duration.
        try {
            // If the INFINITE constant is present, compare by reference
            java.lang.reflect.Field f = Duration.class.getField("INFINITE");
            Duration infiniteConst = (Duration) f.get(null);
            assertSame(infiniteConst, infinite);
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            // Fallback: the infinite duration should be represented by Long.MAX_VALUE milliseconds
            assertEquals(Long.MAX_VALUE, infinite.getMilliseconds());
        }

        // invalid format – should throw IllegalArgumentException
        try {
            Duration.valueOf("notaduration");
            fail("Expected IllegalArgumentException for an invalid duration string");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // null input – also expected to throw IllegalArgumentException
        try {
            Duration.valueOf(null);
            fail("Expected IllegalArgumentException for null duration string");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
