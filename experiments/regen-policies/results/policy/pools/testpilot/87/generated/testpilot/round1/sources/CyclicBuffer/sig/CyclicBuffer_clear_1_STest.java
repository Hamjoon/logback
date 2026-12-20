package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_clear_1_STest {

    @Test
    public void testClear() {
        // Create a buffer with capacity 3 and fill it
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify the buffer is full
        assertEquals(3, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // Clear the buffer
        buffer.clear();

        // After clear the length must be zero
        assertEquals(0, buffer.length());

        // Adding a new element after clear should start from a clean state
        buffer.add("d");
        assertEquals(1, buffer.length());
        assertEquals("d", buffer.get(0));

        // The old elements must no longer be accessible
        // (they would be at indices 1 and 2 if they were still present)
        assertNull(buffer.get(1));
        assertNull(buffer.get(2));
    }
}
