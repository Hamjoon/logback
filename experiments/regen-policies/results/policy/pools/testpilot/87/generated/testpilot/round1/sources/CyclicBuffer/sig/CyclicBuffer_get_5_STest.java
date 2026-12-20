package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_5_STest {

    @Test
    public void testGet() {
        // Create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // When the buffer is empty, get() should return null
        assertNull("Empty buffer should return null", buffer.get());

        // Fill the buffer without overflow
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // The oldest element (the first added) should be returned
        assertEquals("Oldest element should be 'a'", "a", buffer.get());

        // Add one more element to cause overflow (size is 3)
        buffer.add("d"); // this overwrites the original "a"

        // Now the oldest element should be "b"
        assertEquals("After overflow, oldest element should be 'b'", "b", buffer.get());

        // Clear the buffer and verify get() again returns null
        buffer.clear();
        assertNull("Cleared buffer should return null", buffer.get());
    }
}
