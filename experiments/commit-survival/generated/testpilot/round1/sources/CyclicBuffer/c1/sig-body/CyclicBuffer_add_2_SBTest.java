package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_add_2_SBTest {

    @Test
    public void testAdd() {
        // Create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Initially empty
        assertEquals(0, buffer.getLength());

        // Add first element
        buffer.add("a");
        assertEquals(1, buffer.getLength());
        assertEquals("a", buffer.get(0));

        // Fill the buffer to its capacity
        buffer.add("b");
        buffer.add("c");
        assertEquals(3, buffer.getLength());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // Adding a fourth element should overwrite the oldest ("a")
        buffer.add("d");
        assertEquals(3, buffer.getLength());
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // Add two more elements to test further wrap‑around
        buffer.add("e");
        buffer.add("f");
        assertEquals(3, buffer.getLength());
        assertEquals("d", buffer.get(0));
        assertEquals("e", buffer.get(1));
        assertEquals("f", buffer.get(2));
    }
}
