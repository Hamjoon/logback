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
        assertEquals(3, buffer.getLength());

        // Verify the order of elements as they were added
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // Add one more element, which should cause the oldest element ("a") to be overwritten
        buffer.add("d");

        // Length should remain at capacity
        assertEquals(3, buffer.getLength());

        // The buffer should now contain "b", "c", "d" in that order
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // Add two more elements to test further wrap‑around behavior
        buffer.add("e");
        buffer.add("f");

        // After adding "e" and "f", the buffer should contain "d", "e", "f"
        assertEquals("d", buffer.get(0));
        assertEquals("e", buffer.get(1));
        assertEquals("f", buffer.get(2));
    }
}
