package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_length_7_STest {

    @Test
    public void testLength() {
        // Create a cyclic buffer with a capacity of 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Initially the buffer should be empty
        assertEquals("Initial length should be 0", 0, buffer.length());

        // Add elements one by one and verify the length grows until the capacity is reached
        buffer.add("a");
        assertEquals("Length after 1 add", 1, buffer.length());

        buffer.add("b");
        assertEquals("Length after 2 adds", 2, buffer.length());

        buffer.add("c");
        assertEquals("Length after reaching capacity", 3, buffer.length());

        // Adding another element should overwrite the oldest one, but length stays at capacity
        buffer.add("d");
        assertEquals("Length should remain at capacity after overflow", 3, buffer.length());

        // Repeatedly add more elements; length must never exceed the capacity
        for (int i = 0; i < 10; i++) {
            buffer.add("e" + i);
        }
        assertEquals("Length must stay at capacity after many overwrites", 3, buffer.length());
    }
}
