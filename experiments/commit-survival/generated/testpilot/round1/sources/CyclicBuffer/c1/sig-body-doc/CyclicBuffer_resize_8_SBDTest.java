package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CyclicBuffer#resize(int)}.
 */
public class CyclicBuffer_resize_8_SBDTest {

    @Test
    public void testResize() {
        // create a buffer with capacity 5 and fill it
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("a");
        cb.add("b");
        cb.add("c");
        cb.add("d");
        cb.add("e");

        // verify initial state
        assertEquals(5, cb.length());
        assertEquals("a", cb.get(0));
        assertEquals("e", cb.get(4));

        // enlarge the buffer – nothing should be lost
        cb.resize(8);
        assertEquals(5, cb.length());               // still 5 elements
        assertEquals(8, cb.getMaxSize());            // capacity grew
        assertEquals("a", cb.get(0));
        assertEquals("e", cb.get(4));

        // add a few more elements to make sure the new space works
        cb.add("f");
        cb.add("g");
        assertEquals(7, cb.length());
        assertEquals("f", cb.get(5));
        assertEquals("g", cb.get(6));

        // shrink the buffer – only the oldest three elements should remain
        cb.resize(3);
        assertEquals(3, cb.length());
        assertEquals(3, cb.getMaxSize());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));

        // resizing to a negative size must throw IllegalArgumentException
        try {
            cb.resize(-1);
            fail("Expected IllegalArgumentException for negative size");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Negative array size"));
        }
    }
}
