package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_3_SBTest {

    @Test
    public void testGet() {
        // Create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Empty buffer should return null for any index
        assertNull("Empty buffer should return null for index 0", buffer.get(0));

        // Fill the buffer to its capacity
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Valid indices return the expected elements
        assertEquals("Element at index 0 should be 'a'", "a", buffer.get(0));
        assertEquals("Element at index 1 should be 'b'", "b", buffer.get(1));
        assertEquals("Element at index 2 should be 'c'", "c", buffer.get(2));

        // Out‑of‑range indices return null
        assertNull("Negative index should return null", buffer.get(-1));
        assertNull("Index equal to size should return null", buffer.get(3));

        // Add a fourth element, causing the oldest element to be overwritten
        buffer.add("d"); // buffer now contains b, c, d

        // After overflow, the logical order is shifted
        assertEquals("After overflow, index 0 should be 'b'", "b", buffer.get(0));
        assertEquals("After overflow, index 1 should be 'c'", "c", buffer.get(1));
        assertEquals("After overflow, index 2 should be 'd'", "d", buffer.get(2));

        // Still, out‑of‑range indices return null
        assertNull("Index beyond current size after overflow should return null", buffer.get(3));
    }
}
