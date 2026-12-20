package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_3_STest {

    @Test
    public void testGet() {
        // create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // fill it up
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // verify the initial ordering
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // add one more element to force wrap‑around
        buffer.add("d");

        // after wrap‑around the buffer should contain the last three elements: b, c, d
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // The current Logback implementation does not throw an exception for
        // out‑of‑bounds indices; it wraps the index modulo the buffer size.
        // Verify that behaviour.
        assertEquals("b", buffer.get(3));   // equivalent to get(0)
        assertEquals("d", buffer.get(-1));  // equivalent to get(2)
    }
}
