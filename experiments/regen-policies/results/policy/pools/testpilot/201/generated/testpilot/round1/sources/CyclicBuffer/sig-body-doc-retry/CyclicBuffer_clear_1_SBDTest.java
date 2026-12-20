package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_clear_1_SBDTest {

    @Test
    public void testClear() {
        // Create a buffer with a small capacity
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Initially the buffer must be empty
        assertEquals(0, buffer.length());

        // Add a couple of elements
        buffer.add("first");
        buffer.add("second");
        assertEquals(2, buffer.length());
        assertEquals("first", buffer.get(0));
        assertEquals("second", buffer.get(1));

        // Clear the buffer
        buffer.clear();

        // After clearing the length must be zero
        assertEquals(0, buffer.length());

        // The buffer must be reusable after a clear
        buffer.add("third");
        assertEquals(1, buffer.length());
        assertEquals("third", buffer.get(0));
    }
}
