package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import static org.junit.Assert.*;

public class CyclicBuffer_clear_1_STest {

    @Test
    public void testClear() {
        // Create a buffer with capacity 3 and fill it with 4 elements (overflow case)
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        buffer.add("d"); // at this point the buffer should contain ["b","c","d"]

        // Verify the buffer state before clear
        assertEquals(3, buffer.length());
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // Clear the buffer
        buffer.clear();

        // After clear the buffer must be empty
        assertEquals(0, buffer.length());
        assertNull(buffer.get(0));
        assertNull(buffer.get(1));
        assertNull(buffer.get(2));

        // The buffer should be reusable after clear
        buffer.add("x");
        assertEquals(1, buffer.length());
        assertEquals("x", buffer.get(0));
    }
}
