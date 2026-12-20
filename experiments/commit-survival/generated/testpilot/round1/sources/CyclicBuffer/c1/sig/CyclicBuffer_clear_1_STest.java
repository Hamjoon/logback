package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_clear_1_STest {

    @Test
    public void testClear() {
        // Create a buffer with capacity 3 and add two elements
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("first");
        buffer.add("second");

        // Verify the buffer contains the two elements
        assertEquals(2, buffer.length());
        assertEquals("first", buffer.get(0));
        assertEquals("second", buffer.get(1));

        // Clear the buffer
        buffer.clear();

        // After clearing, the buffer should be empty
        assertEquals(0, buffer.length());
        // Accessing any index should return null (out‑of‑range)
        assertNull(buffer.get(0));
        assertNull(buffer.get(1));

        // The buffer should be reusable after clear
        buffer.add("third");
        assertEquals(1, buffer.length());
        assertEquals("third", buffer.get(0));
    }
}
