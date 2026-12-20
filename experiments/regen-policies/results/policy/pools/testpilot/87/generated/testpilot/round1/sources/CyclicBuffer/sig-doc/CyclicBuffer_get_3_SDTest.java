package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_3_SDTest {

    @Test
    public void testGet() {
        // Create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill it with three elements
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Normal indices should return the corresponding elements
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // Out‑of‑range indices (positive) should return null
        assertNull(buffer.get(3));
        assertNull(buffer.get(100));

        // Negative index should also return null
        assertNull(buffer.get(-1));

        // Add a fourth element, causing the oldest ("a") to be overwritten
        buffer.add("d");

        // The buffer now contains "b", "c", "d" in that order (oldest to newest)
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // Again, indices outside the current range should return null
        assertNull(buffer.get(3));
        assertNull(buffer.get(-5));
    }
}
