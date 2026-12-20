package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_3_SBTest {

    @Test
    public void testGet() {
        // create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // fill it once
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // verify normal indexing
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // add a fourth element to trigger wrap‑around
        buffer.add("d");

        // after wrap‑around the buffer should contain the last three elements: b, c, d
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // out‑of‑range indices must return null
        assertNull(buffer.get(-1));
        assertNull(buffer.get(3));
    }
}
