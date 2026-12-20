package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_clear_1_SBTest {

    @Test
    public void testClear() {
        // Create a buffer with a maximum size of 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify that the buffer contains the expected elements
        assertEquals(3, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // Clear the buffer
        buffer.clear();

        // After clearing, the buffer should be empty
        assertEquals(0, buffer.length());

        // Accessing any element should now throw IndexOutOfBoundsException
        try {
            buffer.get(0);
            fail("Expected IndexOutOfBoundsException after clear()");
        } catch (IndexOutOfBoundsException ignored) {
            // Expected exception
        }

        // The buffer should be reusable after clear()
        buffer.add("x");
        assertEquals(1, buffer.length());
        assertEquals("x", buffer.get(0));
    }
}
