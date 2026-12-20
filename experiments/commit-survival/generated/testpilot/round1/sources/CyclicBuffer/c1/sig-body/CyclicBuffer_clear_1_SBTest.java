package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_clear_1_SBTest {

    @Test
    public void testClear() {
        // Create a buffer with capacity 3 and add two elements
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("first");
        buffer.add("second");

        // Verify that the buffer contains the two elements
        assertEquals(2, buffer.length());
        assertEquals("first", buffer.get(0));
        assertEquals("second", buffer.get(1));

        // Clear the buffer
        buffer.clear();

        // After clearing, the buffer should be empty
        assertEquals(0, buffer.length());

        // Adding new elements after clear should work as if the buffer were new
        buffer.add("third");
        assertEquals(1, buffer.length());
        assertEquals("third", buffer.get(0));
    }
}
