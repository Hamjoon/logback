package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_3_SBTest {

    @Test
    public void testGet() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer completely
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify normal retrieval
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // Verify out‑of‑bounds handling
        assertNull(buffer.get(-1));
        assertNull(buffer.get(3));

        // Add a fourth element, causing the oldest element ("a") to be overwritten
        buffer.add("d");

        // The buffer should now contain "b", "c", "d" in that order
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // Out‑of‑bounds should still return null
        assertNull(buffer.get(3));
    }
}
