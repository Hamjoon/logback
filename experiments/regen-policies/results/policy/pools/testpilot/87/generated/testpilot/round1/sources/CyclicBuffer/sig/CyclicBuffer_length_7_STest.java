package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_length_7_STest {

    @Test
    public void testLength() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Initially the buffer is empty
        assertEquals("Length should be 0 for a newly created buffer", 0, buffer.length());

        // Add two elements and verify length increments
        buffer.add("first");
        buffer.add("second");
        assertEquals("Length should be 2 after adding two elements", 2, buffer.length());

        // Add a third element to fill the buffer to its capacity
        buffer.add("third");
        assertEquals("Length should be 3 when buffer reaches its capacity", 3, buffer.length());

        // Add a fourth element, which should overwrite the oldest entry.
        // Length must stay at the maximum capacity.
        buffer.add("fourth");
        assertEquals("Length should remain 3 after overwriting an element", 3, buffer.length());

        // Verify that the buffer still reports the correct length after several overwrites
        buffer.add("fifth");
        buffer.add("sixth");
        assertEquals("Length should still be 3 after multiple overwrites", 3, buffer.length());
    }
}
