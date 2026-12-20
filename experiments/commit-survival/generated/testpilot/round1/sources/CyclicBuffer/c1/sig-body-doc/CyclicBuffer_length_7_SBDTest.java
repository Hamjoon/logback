package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_length_7_SBDTest {

    @Test
    public void testLength() {
        // Create a buffer with a maximum size of 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Initially the buffer is empty
        assertEquals("Length should be 0 for a newly created buffer", 0, buffer.length());

        // Add one element and verify length
        buffer.add("first");
        assertEquals("Length should be 1 after adding one element", 1, buffer.length());

        // Fill the buffer to its capacity
        buffer.add("second");
        buffer.add("third");
        assertEquals("Length should be equal to maxSize (3) when buffer is full", 3, buffer.length());

        // Add another element, causing the oldest element to be overwritten.
        // Length must remain at maxSize.
        buffer.add("fourth");
        assertEquals("Length should stay at maxSize (3) after overflow", 3, buffer.length());
    }
}
