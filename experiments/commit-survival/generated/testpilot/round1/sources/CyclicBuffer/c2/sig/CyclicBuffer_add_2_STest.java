package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_add_2_STest {

    @Test
    public void testAdd() {
        // Create a cyclic buffer with a maximum size of 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer up to its capacity
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify that the buffer contains the three added elements in order
        assertEquals(3, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // Add a fourth element, which should overwrite the oldest ("a")
        buffer.add("d");

        // The buffer should still report a length of 3
        assertEquals(3, buffer.length());

        // The oldest element ("a") should have been discarded; the order should now be b, c, d
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // Add two more elements to cause further overwrites
        buffer.add("e");
        buffer.add("f");

        // After adding "e" and "f", the buffer should contain "d", "e", "f"
        assertEquals("d", buffer.get(0));
        assertEquals("e", buffer.get(1));
        assertEquals("f", buffer.get(2));
    }
}
