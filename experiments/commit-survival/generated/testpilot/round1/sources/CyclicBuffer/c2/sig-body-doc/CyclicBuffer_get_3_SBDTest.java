package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_3_SBDTest {

    @Test
    public void testGet() {
        // Create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer without overflow
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify normal retrieval
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // Verify out‑of‑range indices return null
        assertNull(buffer.get(-1));
        assertNull(buffer.get(3));
        assertNull(buffer.get(100));

        // Add one more element to cause wrap‑around (oldest element "a" is overwritten)
        buffer.add("d");

        // After wrap‑around the buffer should contain "b", "c", "d" in that order
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // Out‑of‑range checks still apply after wrap‑around
        assertNull(buffer.get(-5));
        assertNull(buffer.get(3));
    }
}
