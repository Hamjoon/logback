package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_add_2_SBDTest {

    @Test
    public void testAdd() {
        // Create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer to its capacity
        buffer.add("A");
        buffer.add("B");
        buffer.add("C");

        // Verify length and order after initial fill
        assertEquals(3, buffer.getLength());
        assertEquals("A", buffer.get(0));
        assertEquals("B", buffer.get(1));
        assertEquals("C", buffer.get(2));

        // Add a fourth element – this should overwrite the oldest ("A")
        buffer.add("D");
        assertEquals(3, buffer.getLength());
        assertEquals("B", buffer.get(0));
        assertEquals("C", buffer.get(1));
        assertEquals("D", buffer.get(2));

        // Add two more elements to test further wrap‑around behavior
        buffer.add("E");
        buffer.add("F");
        assertEquals(3, buffer.getLength());
        assertEquals("D", buffer.get(0));
        assertEquals("E", buffer.get(1));
        assertEquals("F", buffer.get(2));
    }
}
