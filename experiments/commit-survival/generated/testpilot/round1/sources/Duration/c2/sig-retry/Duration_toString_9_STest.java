package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Duration#toString()}.
 */
public class Duration_toString_9_STest {

    @Test
    public void testToString() {
        // 5 seconds expressed in milliseconds
        Duration seconds = new Duration(5_000L);
        assertEquals("5 seconds", seconds.toString());

        // 1 millisecond (singular value but implementation uses the unit name as‑is)
        Duration millis = new Duration(1L);
        assertEquals("1 milliseconds", millis.toString());

        // zero minutes expressed in milliseconds
        Duration zero = new Duration(0L);
        assertEquals("0 minutes", zero.toString());
    }
}
