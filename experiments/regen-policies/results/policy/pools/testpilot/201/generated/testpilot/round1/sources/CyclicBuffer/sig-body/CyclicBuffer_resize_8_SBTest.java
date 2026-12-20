package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_resize_8_SBTest {

    @Test
    public void testResize() {
        // create a buffer of size 5 and fill it
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("a");
        cb.add("b");
        cb.add("c");
        cb.add("d");
        cb.add("e");

        // sanity check before resize
        assertEquals(5, cb.getLength());
        assertEquals(5, cb.getMaxSize());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));
        assertEquals("d", cb.get(3));
        assertEquals("e", cb.get(4));

        // enlarge the buffer – all elements must stay intact
        cb.resize(8);
        assertEquals(8, cb.getMaxSize());
        assertEquals(5, cb.getLength());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));
        assertEquals("d", cb.get(3));
        assertEquals("e", cb.get(4));

        // shrink the buffer – only the first three elements should survive
        cb.resize(3);
        assertEquals(3, cb.getMaxSize());
        assertEquals(3, cb.getLength());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));

        // resizing to the same size must be a no‑op
        cb.resize(3);
        assertEquals(3, cb.getMaxSize());
        assertEquals(3, cb.getLength());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));

        // negative size must throw IllegalArgumentException
        try {
            cb.resize(-1);
            fail("Expected IllegalArgumentException for negative size");
        } catch (IllegalArgumentException e) {
            // expected
            assertTrue(e.getMessage().contains("Negative array size"));
        }
    }
}
