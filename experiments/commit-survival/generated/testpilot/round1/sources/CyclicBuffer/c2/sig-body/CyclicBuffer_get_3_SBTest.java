package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_3_SBTest {

    @Test
    public void testGet() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill it partially and verify normal indexing
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // Out‑of‑bounds indices should return null
        assertNull(buffer.get(-1));
        assertNull(buffer.get(3));

        // Add another element to cause wrap‑around
        buffer.add("d"); // now the logical order is ["b","c","d"]

        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // Again, out‑of‑bounds should be null after wrap‑around
        assertNull(buffer.get(-5));
        assertNull(buffer.get(5));
    }
}
