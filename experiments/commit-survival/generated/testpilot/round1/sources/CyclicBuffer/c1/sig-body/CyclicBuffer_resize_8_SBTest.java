package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_resize_8_SBTest {

    @Test
    public void testResize() {
        // create a buffer of size 3 and fill it
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("a");
        cb.add("b");
        cb.add("c");
        assertEquals("initial length should be 3", 3, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));

        // enlarge the buffer – existing elements must stay intact
        cb.resize(5);
        assertEquals("length after enlarging should stay 3", 3, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));

        // we can now add more elements up to the new capacity
        cb.add("d");
        assertEquals("length after adding one more element should be 4", 4, cb.length());
        assertEquals("d", cb.get(3));

        // shrink the buffer – only the oldest elements up to the new size are kept
        cb.resize(2);
        assertEquals("length after shrinking should be 2", 2, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));

        // resizing to the same size must be a no‑op
        int lenBefore = cb.length();
        cb.resize(2);
        assertEquals("length should remain unchanged after resizing to same size", lenBefore, cb.length());

        // negative size must throw IllegalArgumentException
        try {
            cb.resize(-1);
            fail("Expected IllegalArgumentException for negative size");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }
}
