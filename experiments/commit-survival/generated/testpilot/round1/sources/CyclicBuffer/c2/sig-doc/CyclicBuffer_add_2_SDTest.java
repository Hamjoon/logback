package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_add_2_SDTest {

    @Test
    public void testAdd() {
        // Create a cyclic buffer with a capacity of 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Initially the buffer should be empty
        assertEquals(0, buffer.getLength());
        assertEquals(3, buffer.getMaxSize());

        // Add three elements – the buffer should fill up without overwriting
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify length and ordering (oldest element is at index 0)
        assertEquals(3, buffer.getLength());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // Add a fourth element – this should overwrite the oldest ("a")
        buffer.add("d");

        // Length stays at maxSize, and the ordering shifts
        assertEquals(3, buffer.getLength());
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // Adding another element continues the cyclic behaviour
        buffer.add("e");
        assertEquals(3, buffer.getLength());
        assertEquals("c", buffer.get(0));
        assertEquals("d", buffer.get(1));
        assertEquals("e", buffer.get(2));
    }
}
