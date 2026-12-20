package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_5_SBDTest {

    @Test
    public void testGet() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Initially the buffer is empty; get() should return null
        assertNull("Empty buffer should return null on get()", buffer.get());

        // Fill the buffer completely
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Retrieve elements in FIFO order
        assertEquals("First get() should return the oldest element 'a'", "a", buffer.get());
        assertEquals("Second get() should return 'b'", "b", buffer.get());

        // At this point the buffer contains only "c"
        // Add another element to test wrap‑around handling
        buffer.add("d");

        // Now the buffer holds "c" (oldest) and "d"
        assertEquals("Third get() should return 'c' after wrap‑around", "c", buffer.get());
        assertEquals("Fourth get() should return 'd'", "d", buffer.get());

        // Buffer is empty again; further get() calls should return null
        assertNull("Buffer should be empty after all elements are retrieved", buffer.get());
    }
}
