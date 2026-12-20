// Use this package and copy the imports your test needs.
package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_resize_8_STest {

    @Test
    public void testResize() {
        // Create a buffer with initial capacity 3 and fill it
        CyclicBuffer cb = new CyclicBuffer(3);
        cb.add("A");
        cb.add("B");
        cb.add("C");
        cb.add("D"); // buffer now holds B, C, D (oldest element A overwritten)

        // Verify the state before resizing
        assertEquals(3, cb.length());
        assertEquals("B", cb.get(0));
        assertEquals("C", cb.get(1));
        assertEquals("D", cb.get(2));

        // Increase the capacity to 5
        cb.resize(5);
        assertEquals(5, cb.getMaxSize());

        // Existing elements must stay in the same order after growing
        assertEquals(3, cb.length());
        assertEquals("B", cb.get(0));
        assertEquals("C", cb.get(1));
        assertEquals("D", cb.get(2));

        // Add two more elements to fill the new capacity
        cb.add("E");
        cb.add("F"); // buffer now holds B, C, D, E, F

        assertEquals(5, cb.length());
        assertEquals("B", cb.get(0));
        assertEquals("C", cb.get(1));
        assertEquals("D", cb.get(2));
        assertEquals("E", cb.get(3));
        assertEquals("F", cb.get(4));

        // Shrink the capacity to 2 – only the most recent two elements should remain
        cb.resize(2);
        assertEquals(2, cb.getMaxSize());
        assertEquals(2, cb.length());
        assertEquals("E", cb.get(0));
        assertEquals("F", cb.get(1));
    }
}
