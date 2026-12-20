package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_3_SDTest {

    @Test
    public void testGet() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer with four elements; the first one should be overwritten
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        buffer.add("d"); // at this point the buffer holds ["b","c","d"]

        // Verify that get returns the elements in the correct (oldest‑first) order
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // Index equal to the current size should return null
        assertNull(buffer.get(3));

        // Negative index should also return null
        assertNull(buffer.get(-1));
    }
}
