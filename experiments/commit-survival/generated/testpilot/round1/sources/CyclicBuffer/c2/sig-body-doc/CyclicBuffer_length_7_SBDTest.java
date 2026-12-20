package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_length_7_SBDTest {

    @Test
    public void testLength() {
        // Create a cyclic buffer with a maximum size of 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Initially the buffer should be empty
        assertEquals("Length should be 0 for a newly created buffer", 0, buffer.length());

        // Add one element and verify length
        buffer.add("first");
        assertEquals("Length should be 1 after adding one element", 1, buffer.length());

        // Add two more elements to fill the buffer to its max size
        buffer.add("second");
        buffer.add("third");
        assertEquals("Length should be equal to maxSize (3) when buffer is full", 3, buffer.length());

        // Add another element – this should overwrite the oldest entry,
        // but the length must stay at maxSize
        buffer.add("fourth");
        assertEquals("Length must stay at maxSize (3) after overflow", 3, buffer.length());

        // Add several more elements to ensure length never exceeds maxSize
        buffer.add("fifth");
        buffer.add("sixth");
        assertEquals("Length must never exceed maxSize (3) after many insertions", 3, buffer.length());
    }
}
