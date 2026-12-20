package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_5_SDTest {

    @Test
    public void testGet() {
        // Create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Empty buffer should return null
        assertNull("Getting from an empty buffer should return null", buffer.get());

        // Fill the buffer
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");

        // The first call to get() should return the oldest element ("first")
        assertEquals("first", buffer.get());

        // After one removal the buffer length should be 2
        assertEquals(2, buffer.length());

        // The next call should return the next oldest element ("second")
        assertEquals("second", buffer.get());

        // Add a new element after having removed two
        buffer.add("fourth");

        // The buffer now holds "third" and "fourth" in that order
        assertEquals("third", buffer.get());
        assertEquals("fourth", buffer.get());

        // Buffer is empty again; further get() calls should return null
        assertNull("Getting from an empty buffer after all removals should return null", buffer.get());
    }
}
