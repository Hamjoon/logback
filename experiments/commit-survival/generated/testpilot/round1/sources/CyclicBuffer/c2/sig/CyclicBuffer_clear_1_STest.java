package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_clear_1_STest {

    @Test
    public void testClear() {
        // Create a buffer with capacity 5 and add two elements
        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);
        buffer.add("first");
        buffer.add("second");

        // Verify that the elements are present
        assertEquals(2, buffer.length());
        assertEquals("first", buffer.get(0));
        assertEquals("second", buffer.get(1));

        // Clear the buffer
        buffer.clear();

        // After clearing, length should be zero and previous entries should be inaccessible (null)
        assertEquals(0, buffer.length());
        assertNull(buffer.get(0));
        assertNull(buffer.get(1));

        // The buffer should be reusable after clear
        buffer.add("third");
        assertEquals(1, buffer.length());
        assertEquals("third", buffer.get(0));
    }
}
