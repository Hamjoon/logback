package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_length_7_SBTest {

    @Test
    public void testLength() {
        // Create a cyclic buffer with a maximum size of 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Initially the buffer should be empty
        assertEquals("Length should be 0 for a newly created buffer", 0, buffer.length());

        // Add one element and verify length
        buffer.add("first");
        assertEquals("Length should be 1 after adding one element", 1, buffer.length());

        // Add two more elements to fill the buffer to its capacity
        buffer.add("second");
        buffer.add("third");
        assertEquals("Length should be 3 when buffer is full", 3, buffer.length());

        // Add another element; the buffer should overwrite the oldest entry
        // but the reported length must remain at the maximum size
        buffer.add("fourth");
        assertEquals("Length should stay at max size (3) after overflow", 3, buffer.length());

        // Clear the buffer and verify length resets to 0
        buffer.clear();
        assertEquals("Length should be 0 after clear()", 0, buffer.length());
    }
}
