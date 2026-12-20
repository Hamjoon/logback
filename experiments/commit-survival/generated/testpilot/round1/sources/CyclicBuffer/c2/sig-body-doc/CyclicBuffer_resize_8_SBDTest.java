package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_resize_8_SBDTest {

    @Test
    public void testResize() {
        // 1. Initialise a buffer with capacity 3 and fill it.
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("a");
        cb.add("b");
        cb.add("c");
        assertEquals(3, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));

        // 2. Enlarge the buffer – existing elements must stay intact.
        cb.resize(5);
        assertEquals(3, cb.length()); // still only three elements stored
        cb.add("d");
        cb.add("e");
        assertEquals(5, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));
        assertEquals("d", cb.get(3));
        assertEquals("e", cb.get(4));

        // 3. Shrink the buffer – it should keep the oldest elements up to the new size.
        cb.resize(2);
        assertEquals(2, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));

        // 4. Negative size must raise an IllegalArgumentException.
        try {
            cb.resize(-1);
            fail("Expected IllegalArgumentException for negative size");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
