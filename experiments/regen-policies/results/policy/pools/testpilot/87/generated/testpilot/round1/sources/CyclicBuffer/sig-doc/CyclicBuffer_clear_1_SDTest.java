package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_clear_1_SDTest {

    @Test
    public void testClear() {
        // Create a buffer with capacity 3 and fill it
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");

        // Verify that the buffer is filled correctly
        assertEquals(3, buffer.length());
        assertEquals("first", buffer.get(0));
        assertEquals("second", buffer.get(1));
        assertEquals("third", buffer.get(2));

        // Clear the buffer
        buffer.clear();

        // After clearing, length must be zero and get should return null for any index
        assertEquals(0, buffer.length());
        assertNull(buffer.get(0));
        assertNull(buffer.get(1));

        // The buffer should be reusable after clear
        buffer.add("new");
        assertEquals(1, buffer.length());
        assertEquals("new", buffer.get(0));
    }
}
