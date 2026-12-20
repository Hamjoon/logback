package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_length_7_SBDTest {

    @Test
    public void testLength() {
        // Create a cyclic buffer with a maximum size of 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Initially the buffer should be empty
        assertEquals("Length should be 0 for a newly created buffer", 0, buffer.length());

        // Add first element and verify length
        buffer.add("first");
        assertEquals("Length should be 1 after adding one element", 1, buffer.length());

        // Add second element and verify length
        buffer.add("second");
        assertEquals("Length should be 2 after adding two elements", 2, buffer.length());

        // Add third element and verify length reaches maxSize
        buffer.add("third");
        assertEquals("Length should be 3 after reaching maxSize", 3, buffer.length());

        // Add a fourth element; length should stay at maxSize (3) because the buffer overwrites old entries
        buffer.add("fourth");
        assertEquals("Length should remain 3 after exceeding maxSize", 3, buffer.length());
    }
}
