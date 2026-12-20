package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_length_7_SBTest {

    @Test
    public void testLength() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Initially the buffer should be empty
        assertEquals("Initial length should be 0", 0, buffer.length());

        // Add one element and verify length
        buffer.add("first");
        assertEquals("Length after adding 1 element", 1, buffer.length());

        // Add two more elements to fill the buffer
        buffer.add("second");
        buffer.add("third");
        assertEquals("Length after filling the buffer", 3, buffer.length());

        // Add another element; the buffer should overwrite the oldest entry
        // but the reported length must stay at the capacity (3)
        buffer.add("fourth");
        assertEquals("Length after overflow should remain at capacity", 3, buffer.length());

        // Verify that the buffer still contains three elements (the most recent ones)
        // In Logback's CyclicBuffer, get(0) returns the oldest element currently stored.
        assertEquals("Oldest element after overflow should be 'second'", "second", buffer.get(0));
        assertEquals("Middle element after overflow should be 'third'", "third", buffer.get(1));
        assertEquals("Most recent element after overflow should be 'fourth'", "fourth", buffer.get(2));
    }
}
