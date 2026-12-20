package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_length_7_SBTest {

    @Test
    public void testLength() {
        // Create a cyclic buffer with a maximum size of 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Initially the buffer is empty
        assertEquals("Length should be 0 for a newly created buffer", 0, buffer.length());

        // Add first element
        buffer.add("first");
        assertEquals("Length should be 1 after adding one element", 1, buffer.length());

        // Add second element
        buffer.add("second");
        assertEquals("Length should be 2 after adding two elements", 2, buffer.length());

        // Add third element – buffer reaches its max size
        buffer.add("third");
        assertEquals("Length should be 3 when buffer reaches its max size", 3, buffer.length());

        // Add fourth element – should overwrite the oldest but length stays at max size
        buffer.add("fourth");
        assertEquals("Length should remain 3 after overwriting an element", 3, buffer.length());

        // Add a few more elements to ensure length never exceeds max size
        buffer.add("fifth");
        buffer.add("sixth");
        assertEquals("Length should still be 3 after multiple overwrites", 3, buffer.length());
    }
}
