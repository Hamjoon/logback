package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_3_SDTest {

    @Test
    public void testGet() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer without overflow
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify normal retrieval
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // Out‑of‑range indices should return null
        assertNull(buffer.get(-1));
        assertNull(buffer.get(3));

        // Add one more element to cause overflow (oldest element "a" is dropped)
        buffer.add("d");

        // Buffer now contains "b", "c", "d" in that order (oldest to newest)
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // Again, out‑of‑range indices should return null
        assertNull(buffer.get(-1));
        assertNull(buffer.get(3));
    }
}
