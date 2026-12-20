package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_length_7_SDTest {

    @Test
    public void testLength() {
        // Create a cyclic buffer with a maximum size of 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Initially the buffer should be empty
        assertEquals("Length should be 0 for a newly created buffer", 0, buffer.length());

        // Add one element and verify length increments
        buffer.add("first");
        assertEquals("Length should be 1 after adding one element", 1, buffer.length());

        // Add two more elements (reaching maxSize) and verify length equals maxSize
        buffer.add("second");
        buffer.add("third");
        assertEquals("Length should be 3 after filling the buffer to its maxSize", 3, buffer.length());

        // Add another element; the buffer should overwrite the oldest entry,
        // but length must remain at maxSize (3)
        buffer.add("fourth");
        assertEquals("Length should stay at maxSize (3) after overwriting", 3, buffer.length());

        // Verify that the buffer still reports the correct length after multiple overwrites
        buffer.add("fifth");
        buffer.add("sixth");
        assertEquals("Length should still be maxSize (3) after several overwrites", 3, buffer.length());
    }
}
