package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_clear_1_SBDTest {

    @Test
    public void testClear() {
        // Create a buffer with a small capacity and fill it partially
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("first");
        buffer.add("second");

        // Verify the buffer is populated
        assertEquals(2, buffer.getLength());
        assertEquals("first", buffer.get(0));
        assertEquals("second", buffer.get(1));

        // Clear the buffer
        buffer.clear();

        // After clear the buffer should be empty and its internal state reset
        assertEquals(0, buffer.getLength());
        assertTrue(buffer.isEmpty());

        // Accessing any element should now throw an IndexOutOfBoundsException
        try {
            buffer.get(0);
            fail("Expected IndexOutOfBoundsException after clear");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // The buffer should be reusable after clear
        buffer.add("third");
        assertEquals(1, buffer.getLength());
        assertEquals("third", buffer.get(0));
    }
}
