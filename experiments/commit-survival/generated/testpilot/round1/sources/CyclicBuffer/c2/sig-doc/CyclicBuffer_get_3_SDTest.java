package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_3_SDTest {

    @Test
    public void testGet() {
        // Create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Empty buffer should return null for any index
        assertNull("Empty buffer should return null for index 0", buffer.get(0));
        assertNull("Empty buffer should return null for negative index", buffer.get(-1));
        assertNull("Empty buffer should return null for out‑of‑range index", buffer.get(5));

        // Fill the buffer without overflow
        buffer.add("A");
        buffer.add("B");
        buffer.add("C");

        // Verify normal retrieval order (oldest -> newest)
        assertEquals("A", buffer.get(0));
        assertEquals("B", buffer.get(1));
        assertEquals("C", buffer.get(2));

        // Out‑of‑range indices should still return null
        assertNull("Index equal to size should return null", buffer.get(3));
        assertNull("Index greater than size should return null", buffer.get(10));
        assertNull("Negative index should return null", buffer.get(-1));

        // Add one more element to cause circular overwrite
        buffer.add("D");

        // After overflow the buffer should contain B, C, D (oldest is B)
        assertEquals("B", buffer.get(0));
        assertEquals("C", buffer.get(1));
        assertEquals("D", buffer.get(2));

        // Length should remain at the configured capacity
        assertEquals(3, buffer.length());
    }
}
