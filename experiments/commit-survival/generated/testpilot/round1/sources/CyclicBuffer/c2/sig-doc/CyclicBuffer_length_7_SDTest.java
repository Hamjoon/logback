package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_length_7_SDTest {

    @Test
    public void testLength() {
        // Create a buffer with a maximum size of 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Initially the buffer should be empty
        assertEquals("Length should be 0 for a newly created buffer", 0, buffer.length());

        // Add one element and verify length increments
        buffer.add("first");
        assertEquals("Length should be 1 after adding one element", 1, buffer.length());

        // Add two more elements (still below maxSize)
        buffer.add("second");
        buffer.add("third");
        assertEquals("Length should be 3 after filling the buffer to its maxSize", 3, buffer.length());

        // Add another element, causing an overwrite; length must stay at maxSize
        buffer.add("fourth");
        assertEquals("Length should remain 3 after overwriting an element", 3, buffer.length());
    }
}
