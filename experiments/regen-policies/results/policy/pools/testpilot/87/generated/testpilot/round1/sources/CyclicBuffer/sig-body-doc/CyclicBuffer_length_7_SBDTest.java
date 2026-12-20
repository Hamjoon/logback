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

        // Add elements one by one and verify the length grows accordingly
        buffer.add("first");
        assertEquals("Length should be 1 after adding one element", 1, buffer.length());

        buffer.add("second");
        assertEquals("Length should be 2 after adding two elements", 2, buffer.length());

        buffer.add("third");
        assertEquals("Length should be 3 after reaching max size", 3, buffer.length());

        // Adding another element should overwrite the oldest one but length stays at maxSize
        buffer.add("fourth");
        assertEquals("Length should remain at maxSize (3) after overflow", 3, buffer.length());
    }
}
