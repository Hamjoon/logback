package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_clear_1_SBDTest {

    @Test
    public void testClear() {
        // Create a buffer with a maximum size of 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Initially the buffer should be empty
        assertEquals(0, buffer.length());

        // Fill the buffer to its capacity
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");
        assertEquals(3, buffer.length());
        assertEquals("first", buffer.get(0));
        assertEquals("second", buffer.get(1));
        assertEquals("third", buffer.get(2));

        // Add one more element – this should overwrite the oldest entry ("first")
        buffer.add("fourth");
        assertEquals(3, buffer.length());
        assertEquals("second", buffer.get(0));
        assertEquals("third",  buffer.get(1));
        assertEquals("fourth", buffer.get(2));

        // Clear the buffer – it should be empty and ready for fresh inserts
        buffer.clear();
        assertEquals(0, buffer.length());

        // Verify that the buffer works correctly after being cleared
        buffer.add("new");
        assertEquals(1, buffer.length());
        assertEquals("new", buffer.get(0));
    }
}
