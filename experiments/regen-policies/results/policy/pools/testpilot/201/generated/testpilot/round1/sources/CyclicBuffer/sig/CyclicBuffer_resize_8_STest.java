package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_resize_8_STest {

    @Test
    public void testResize() {
        // Create a buffer with initial capacity 3 and fill it
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify initial state
        assertEquals(3, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // Resize to a larger capacity (5) – existing elements must stay unchanged
        buffer.resize(5);
        assertEquals(3, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // Add two more elements to fill the new capacity
        buffer.add("d");
        buffer.add("e");
        assertEquals(5, buffer.length());
        assertEquals("d", buffer.get(3));
        assertEquals("e", buffer.get(4));

        // Shrink the buffer to a smaller capacity (2) – only the most recent elements should remain
        buffer.resize(2);
        assertEquals(2, buffer.length());
        // After shrinking, the buffer should contain the two newest entries: "d" and "e"
        assertEquals("d", buffer.get(0));
        assertEquals("e", buffer.get(1));

        // Adding a new element when the buffer is full should overwrite the oldest entry
        buffer.add("f");
        assertEquals(2, buffer.length());
        // Now the buffer should contain "e" and "f"
        assertEquals("e", buffer.get(0));
        assertEquals("f", buffer.get(1));
    }
}
