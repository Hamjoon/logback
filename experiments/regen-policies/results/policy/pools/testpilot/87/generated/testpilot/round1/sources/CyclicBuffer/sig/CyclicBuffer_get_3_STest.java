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

        // out‑of‑bounds accesses must throw IndexOutOfBoundsException
        try {
            buffer.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            buffer.get(-1);
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
