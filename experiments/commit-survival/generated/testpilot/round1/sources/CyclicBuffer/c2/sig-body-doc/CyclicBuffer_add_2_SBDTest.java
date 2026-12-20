package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_add_2_SBDTest {

    @Test
    public void testAdd() {
        // Create a cyclic buffer with a maximum size of 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer up to its capacity
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify that the buffer reports the correct length
        assertEquals("Length after filling to capacity", 3, buffer.getLength());

        // Verify the order of elements (oldest first)
        assertEquals("First element", "a", buffer.get(0));
        assertEquals("Second element", "b", buffer.get(1));
        assertEquals("Third element", "c", buffer.get(2));

        // Add one more element, causing the oldest element to be overwritten
        buffer.add("d");

        // Length should stay at the maximum size
        assertEquals("Length after overflow", 3, buffer.getLength());

        // The buffer should now contain the three most recent elements: b, c, d
        assertEquals("Element after overflow at index 0", "b", buffer.get(0));
        assertEquals("Element after overflow at index 1", "c", buffer.get(1));
        assertEquals("Element after overflow at index 2", "d", buffer.get(2));

        // Add two more elements to test further wrap‑around
        buffer.add("e");
        buffer.add("f");

        // Expected content now: d, e, f
        assertEquals("Element after second overflow at index 0", "d", buffer.get(0));
        assertEquals("Element after second overflow at index 1", "e", buffer.get(1));
        assertEquals("Element after second overflow at index 2", "f", buffer.get(2));
    }
}
