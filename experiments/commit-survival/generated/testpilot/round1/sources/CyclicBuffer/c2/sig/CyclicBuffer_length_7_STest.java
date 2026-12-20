package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_length_7_STest {

    @Test
    public void testLength() {
        // Create a cyclic buffer with a capacity of 3
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(3);

        // Initially the buffer should be empty
        assertEquals("Initial length should be 0", 0, buffer.length());

        // Add first element and verify length
        buffer.add("first");
        assertEquals("Length after 1 add should be 1", 1, buffer.length());

        // Add second element and verify length
        buffer.add("second");
        assertEquals("Length after 2 adds should be 2", 2, buffer.length());

        // Add third element (reaches capacity) and verify length
        buffer.add("third");
        assertEquals("Length after reaching capacity should be 3", 3, buffer.length());

        // Add a fourth element; length should stay at capacity (3)
        buffer.add("fourth");
        assertEquals("Length should remain at capacity (3) after overflow", 3, buffer.length());
    }
}
