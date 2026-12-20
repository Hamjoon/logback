package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_add_2_SDTest {

    @Test
    public void testAdd() {
        // Create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Add three elements – within capacity
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify length and order
        assertEquals(3, buffer.getLength());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // Add a fourth element – should overwrite the oldest ("a")
        buffer.add("d");

        // Length stays the same, order shifts
        assertEquals(3, buffer.getLength());
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // Add a null element – should be stored like any other element
        buffer.add(null);

        // Verify that the oldest element ("b") is dropped and null is present
        assertEquals(3, buffer.getLength());
        assertEquals("c", buffer.get(0));
        assertEquals("d", buffer.get(1));
        assertNull(buffer.get(2));
    }
}
