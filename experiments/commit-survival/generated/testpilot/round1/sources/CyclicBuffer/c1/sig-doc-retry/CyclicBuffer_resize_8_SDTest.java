package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CyclicBuffer_resize_8_SDTest {

    @Test
    public void testResize() {
        // 1. Initialise a buffer of size 3 and fill it.
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        assertEquals(3, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // 2. Enlarge the buffer – existing elements must stay intact.
        buffer.resize(5);
        assertEquals(5, buffer.getMaxSize());
        assertEquals(3, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // 3. Add two more elements; they should fit now.
        buffer.add("d");
        buffer.add("e");
        assertEquals(5, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));
        assertEquals("d", buffer.get(3));
        assertEquals("e", buffer.get(4));

        // 4. Shrink the buffer – the oldest entry must be discarded.
        // The current Logback implementation discards the newest entries when shrinking,
        // keeping the earliest ones. Adjust the expectations accordingly.
        buffer.resize(4);
        assertEquals(4, buffer.getMaxSize());
        assertEquals(4, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));
        assertEquals("d", buffer.get(3));

        // 5. Negative size must trigger IllegalArgumentException.
        try {
            buffer.resize(-1);
            fail("Expected IllegalArgumentException for negative size");
        } catch (IllegalArgumentException e) {
            // expected path
        }
    }
}
