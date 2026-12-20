package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_add_2_SBDTest {

    @Test
    public void testAdd() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer to its capacity
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify the buffer contains the three inserted elements in order
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));
        assertEquals(3, buffer.length());

        // Add a fourth element, which should overwrite the oldest ("a")
        buffer.add("d");

        // Now the buffer should contain "b", "c", "d" in that order
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));
        // Length must still be the maximum size
        assertEquals(3, buffer.length());
    }
}
