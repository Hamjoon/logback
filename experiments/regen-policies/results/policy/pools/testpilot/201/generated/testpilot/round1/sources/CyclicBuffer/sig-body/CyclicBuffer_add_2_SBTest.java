package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_add_2_SBTest {

    @Test
    public void testAdd() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer to its capacity
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify that the buffer reports the correct length
        assertEquals("Buffer length after filling to capacity", 3, buffer.getLength());

        // Verify the order of elements (oldest first)
        assertEquals("First element should be 'a'", "a", buffer.get(0));
        assertEquals("Second element should be 'b'", "b", buffer.get(1));
        assertEquals("Third element should be 'c'", "c", buffer.get(2));

        // Add one more element to cause overflow
        buffer.add("d");

        // Length should remain at max capacity
        assertEquals("Buffer length after overflow", 3, buffer.getLength());

        // The oldest element ('a') should have been discarded
        assertEquals("First element after overflow should be 'b'", "b", buffer.get(0));
        assertEquals("Second element after overflow should be 'c'", "c", buffer.get(1));
        assertEquals("Third element after overflow should be 'd'", "d", buffer.get(2));

        // Add two more elements to further test the cyclic behavior
        buffer.add("e");
        buffer.add("f");

        // Expected contents now are 'd', 'e', 'f'
        assertEquals("First element after two more adds should be 'd'", "d", buffer.get(0));
        assertEquals("Second element after two more adds should be 'e'", "e", buffer.get(1));
        assertEquals("Third element after two more adds should be 'f'", "f", buffer.get(2));
    }
}
