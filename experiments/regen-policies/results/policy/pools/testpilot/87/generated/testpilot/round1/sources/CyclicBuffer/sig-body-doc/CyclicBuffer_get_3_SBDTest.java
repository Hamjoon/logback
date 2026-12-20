package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_3_SBDTest {

    @Test
    public void testGet() {
        // Create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Empty buffer should return null for any index
        assertNull(buffer.get(0));
        assertNull(buffer.get(-1));
        assertNull(buffer.get(1));

        // Fill the buffer partially
        buffer.add("a");
        buffer.add("b");

        // Verify ordering and out‑of‑range handling
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertNull(buffer.get(2));   // still out of range
        assertNull(buffer.get(-1));  // negative index

        // Fill to full capacity
        buffer.add("c");
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));
        assertNull(buffer.get(3));   // beyond current size

        // Add one more element to cause wrap‑around (oldest element "a" is overwritten)
        buffer.add("d");
        // Buffer now contains: b, c, d (in that order)
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));
        assertNull(buffer.get(3));   // still out of range
        assertNull(buffer.get(-1));  // negative index
    }
}
