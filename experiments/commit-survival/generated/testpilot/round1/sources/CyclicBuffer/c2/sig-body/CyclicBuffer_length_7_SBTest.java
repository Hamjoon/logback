package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_length_7_SBTest {

    @Test
    public void testLength() {
        // Create a cyclic buffer with a capacity of 5
        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);

        // Initially the buffer should be empty
        assertEquals("Initial length should be 0", 0, buffer.length());

        // Add three elements and verify the length
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");
        assertEquals("Length after adding 3 elements should be 3", 3, buffer.length());

        // Add more elements to exceed the capacity and verify that length caps at the max size
        buffer.add("fourth");
        buffer.add("fifth");
        buffer.add("sixth");
        buffer.add("seventh");
        assertEquals("Length should not exceed the buffer capacity (5)", 5, buffer.length());
    }
}
