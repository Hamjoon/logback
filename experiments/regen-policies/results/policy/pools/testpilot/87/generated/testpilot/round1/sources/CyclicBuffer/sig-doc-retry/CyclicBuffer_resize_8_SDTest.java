package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_resize_8_SDTest {

    @Test
    public void testResize() {
        // -----------------------------------------------------------------
        // 1. Normal resize to a larger capacity – existing elements must stay.
        // -----------------------------------------------------------------
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // sanity check before resize
        assertEquals(3, buffer.getMaxSize());
        // use the correct method name for the current CyclicBuffer implementation
        assertEquals(3, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // enlarge the buffer
        buffer.resize(5);
        assertEquals(5, buffer.getMaxSize());
        // length and content must be unchanged
        assertEquals(3, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // -----------------------------------------------------------------
        // 2. Resize to a smaller capacity – only the most recent elements survive.
        // -----------------------------------------------------------------
        buffer.resize(2);
        assertEquals(2, buffer.getMaxSize());
        // after shrinking, only the last two elements ("b","c") should remain
        assertEquals(2, buffer.length());
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));

        // -----------------------------------------------------------------
        // 3. Illegal argument – negative size must throw IllegalArgumentException.
        // -----------------------------------------------------------------
        try {
            buffer.resize(-1);
            fail("Expected IllegalArgumentException for negative size");
        } catch (IllegalArgumentException e) {
            // expected path
        }
    }
}
