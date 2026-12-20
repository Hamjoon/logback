package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_3_SBDTest {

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

        // Out‑of‑range indices should return null
        assertNull(buffer.get(-1));
        assertNull(buffer.get(3));

        // Add a fourth element to cause wrap‑around
        buffer.add("d"); // buffer now holds b, c, d

        // Verify that the buffer has correctly wrapped
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // Again, out‑of‑range after wrap‑around should be null
        assertNull(buffer.get(-1));
        assertNull(buffer.get(3));
    }
}
