package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_clear_1_SDTest {

    @Test
    public void testClear() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Populate the buffer
        buffer.add("first");
        buffer.add("second");

        // Verify that the buffer contains the added elements
        assertEquals(2, buffer.length());
        assertEquals("first", buffer.get(0));
        assertEquals("second", buffer.get(1));

        // Clear the buffer
        buffer.clear();

        // After clearing, the buffer should be empty
        assertEquals(0, buffer.length());
        // get(0) should return null when the buffer is empty
        assertNull(buffer.get(0));

        // Adding new elements after clear should start from a clean state
        buffer.add("third");
        assertEquals(1, buffer.length());
        assertEquals("third", buffer.get(0));
    }
}
