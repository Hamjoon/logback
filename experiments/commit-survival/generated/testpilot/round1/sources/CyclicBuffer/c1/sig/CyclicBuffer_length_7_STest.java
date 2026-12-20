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
        assertEquals("Initial length should be 0", 0, buffer.length());

        // Add one element and verify length
        buffer.add("first");
        assertEquals("Length after adding one element", 1, buffer.length());

        // Fill the buffer to its capacity
        buffer.add("second");
        buffer.add("third");
        assertEquals("Length after filling to capacity", 3, buffer.length());

        // Add another element – the buffer should overwrite the oldest entry
        // but the reported length must stay at the maximum capacity
        buffer.add("fourth");
        assertEquals("Length after overflow should stay at capacity", 3, buffer.length());

        // Clear the buffer and verify length resets to 0
        buffer.clear();
        assertEquals("Length after clear should be 0", 0, buffer.length());
    }
}
