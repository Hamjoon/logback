package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_resize_8_SDTest {

    @Test
    public void testResize() {
        // create a buffer with initial capacity 3 and fill it
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("a");
        cb.add("b");
        cb.add("c");

        // verify initial state
        assertEquals(3, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));

        // enlarge the buffer – existing elements must stay unchanged
        cb.resize(5);
        assertEquals(5, cb.getMaxSize());
        assertEquals(3, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));

        // add two more elements to fill the new capacity
        cb.add("d");
        cb.add("e");
        assertEquals(5, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));
        assertEquals("d", cb.get(3));
        assertEquals("e", cb.get(4));

        // shrink the buffer – the implementation keeps the oldest elements
        // (i.e., the first elements that were added) when the size is reduced.
        cb.resize(2);
        assertEquals(2, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));

        // negative size must trigger IllegalArgumentException
        try {
            cb.resize(-1);
            fail("Expected IllegalArgumentException for negative size");
        } catch (IllegalArgumentException ignored) {
            // expected exception
        }
    }
}
