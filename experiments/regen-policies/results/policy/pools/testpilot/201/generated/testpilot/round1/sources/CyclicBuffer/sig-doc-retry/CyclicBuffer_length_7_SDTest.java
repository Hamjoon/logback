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
        assertEquals("Initial length should be 0", 0, buffer.length());

        // Add one element and verify length
        buffer.add("first");
        assertEquals("Length after adding 1 element", 1, buffer.length());

        // Add two more elements (reaching max size)
        buffer.add("second");
        buffer.add("third");
        assertEquals("Length after reaching max size", 3, buffer.length());

        // Add another element – the buffer should overwrite the oldest entry
        // but the length must stay at the configured max size
        buffer.add("fourth");
        assertEquals("Length should remain at max size after overflow", 3, buffer.length());

        // Verify that the buffer still contains exactly three elements
        // (the oldest element "first" should have been overwritten)
        // After overflow the buffer holds: "second", "third", "fourth"
        // get(0) returns the oldest element currently stored
        assertEquals("oldest element should be 'second'", "second", buffer.get(0));
        assertEquals("next element should be 'third'", "third", buffer.get(1));
        assertEquals("most recent element should be 'fourth'", "fourth", buffer.get(2));
    }
}
