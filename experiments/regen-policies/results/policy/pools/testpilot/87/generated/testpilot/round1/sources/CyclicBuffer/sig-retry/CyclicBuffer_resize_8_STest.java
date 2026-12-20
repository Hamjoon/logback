package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_resize_8_STest {

    @Test
    public void testResize() {
        // ---------- 1. Resize to a larger capacity ----------
        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);
        // Fill the buffer completely
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        buffer.add("d");
        buffer.add("e");
        assertEquals(5, buffer.length());

        // Resize to a larger size (7)
        buffer.resize(7);
        // Existing elements must be preserved in the same order
        assertEquals(5, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));
        assertEquals("d", buffer.get(3));
        assertEquals("e", buffer.get(4));

        // Adding new elements should now be possible up to the new capacity
        buffer.add("f");
        buffer.add("g");
        assertEquals(7, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));
        assertEquals("d", buffer.get(3));
        assertEquals("e", buffer.get(4));
        assertEquals("f", buffer.get(5));
        assertEquals("g", buffer.get(6));

        // ---------- 2. Resize to a smaller capacity ----------
        // Add one more element to cause an overwrite (oldest element "a" is dropped)
        buffer.add("h"); // buffer now holds b,c,d,e,f,g,h (length still 7)
        // Verify current state before shrinking
        assertEquals(7, buffer.length());
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));
        assertEquals("e", buffer.get(3));
        assertEquals("f", buffer.get(4));
        assertEquals("g", buffer.get(5));
        assertEquals("h", buffer.get(6));

        // Shrink to size 3 – the implementation keeps the oldest elements
        buffer.resize(3);
        assertEquals(3, buffer.length());
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // Adding after shrinking should respect the new (smaller) capacity
        buffer.add("i"); // overwrites the oldest element ("b")
        buffer.add("j"); // overwrites the next oldest ("c")
        assertEquals(3, buffer.length());
        assertEquals("d", buffer.get(0));
        assertEquals("i", buffer.get(1));
        assertEquals("j", buffer.get(2));
    }
}
