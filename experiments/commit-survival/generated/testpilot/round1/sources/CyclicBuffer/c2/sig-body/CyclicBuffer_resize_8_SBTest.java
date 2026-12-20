package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CyclicBuffer_resize_8_SBTest {

    @Test
    public void testResize() {
        // create a buffer with capacity 5 and fill it
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("a");
        cb.add("b");
        cb.add("c");
        cb.add("d");
        cb.add("e");

        // sanity check the initial state
        assertEquals(5, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("e", cb.get(4));

        // ---- resize to a smaller capacity (3) ----
        cb.resize(3);
        // after shrinking, only the three oldest elements should remain
        assertEquals(3, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));

        // adding a new element now overwrites the oldest one (a)
        cb.add("x");
        assertEquals(3, cb.length());
        assertEquals("b", cb.get(0));
        assertEquals("c", cb.get(1));
        assertEquals("x", cb.get(2));

        // ---- resize to a larger capacity (6) ----
        cb.resize(6);
        // existing elements must stay in the same order
        assertEquals(3, cb.length());
        assertEquals("b", cb.get(0));
        assertEquals("c", cb.get(1));
        assertEquals("x", cb.get(2));

        // now we can add more elements without overwriting
        cb.add("y");
        cb.add("z");
        assertEquals(5, cb.length());
        assertEquals("b", cb.get(0));
        assertEquals("c", cb.get(1));
        assertEquals("x", cb.get(2));
        assertEquals("y", cb.get(3));
        assertEquals("z", cb.get(4));

        // ---- resize to the same size (no‑op) ----
        int lengthBefore = cb.length();
        cb.resize(6);
        assertEquals(lengthBefore, cb.length());

        // ---- negative size must throw IllegalArgumentException ----
        try {
            cb.resize(-1);
            fail("Expected IllegalArgumentException for negative size");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Negative array size"));
        }
    }
}
