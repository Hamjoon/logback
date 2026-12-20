package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_3_STest {

    @Test
    public void testGet() {
        // create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // fill it completely
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // verify normal retrieval
        assertEquals(3, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // add one more element to cause overflow (oldest element should be dropped)
        buffer.add("d");

        // after overflow the buffer should contain b, c, d
        assertEquals(3, buffer.length());
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // verify that illegal indexes throw the appropriate exception
        try {
            buffer.get(-1);
            fail("Expected IllegalArgumentException for negative index");
        } catch (IllegalArgumentException ignored) {
            // expected for negative index
        }

        try {
            buffer.get(3);
            fail("Expected IndexOutOfBoundsException for index equal to length");
        } catch (IndexOutOfBoundsException ignored) {
            // expected for out‑of‑range positive index
        }
    }
}
