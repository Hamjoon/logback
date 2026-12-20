package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CyclicBuffer_resize_8_SBTest {

    @Test
    public void testResize() {
        // create a buffer of size 3 and fill it
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("a");
        cb.add("b");
        cb.add("c");

        // verify initial state
        assertEquals(3, cb.getLength());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));

        // enlarge the buffer – existing elements must stay intact
        cb.resize(5);
        assertEquals(3, cb.getLength());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));
        assertEquals("c", cb.get(2));

        // add two more elements to the enlarged buffer
        cb.add("d");
        cb.add("e");
        assertEquals(5, cb.getLength());
        assertEquals("d", cb.get(3));
        assertEquals("e", cb.get(4));

        // shrink the buffer – only the oldest elements that fit should remain
        cb.resize(2);
        assertEquals(2, cb.getLength());
        assertEquals("a", cb.get(0));
        assertEquals("b", cb.get(1));

        // negative size must throw IllegalArgumentException
        try {
            cb.resize(-1);
            fail("Expected IllegalArgumentException for negative size");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Negative array size"));
        }
    }
}
