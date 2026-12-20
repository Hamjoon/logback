package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_5_SBTest {

    @Test
    public void testGet() {
        // Create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");

        // Verify FIFO order of get()
        assertEquals("first", buffer.get());
        assertEquals("second", buffer.get());

        // After two gets, add another element to ensure circular behaviour
        buffer.add("fourth");

        // The next get should return the third element that was originally added
        assertEquals("third", buffer.get());

        // Then the element added after the two gets
        assertEquals("fourth", buffer.get());

        // Buffer is now empty; further get() should return null
        assertNull(buffer.get());
    }
}
