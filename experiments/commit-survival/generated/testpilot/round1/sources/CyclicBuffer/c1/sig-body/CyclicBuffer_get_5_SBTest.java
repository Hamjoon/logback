package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_5_SBTest {

    @Test
    public void testGet() {
        // ----- Basic FIFO behavior -----
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Empty buffer should return null
        assertNull(buffer.get());

        // Fill the buffer
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Elements are returned in the order they were added
        assertEquals("a", buffer.get());
        assertEquals("b", buffer.get());
        assertEquals("c", buffer.get());

        // Buffer is empty again
        assertNull(buffer.get());

        // ----- Wrap‑around behavior -----
        CyclicBuffer<Integer> wrapBuffer = new CyclicBuffer<>(2);
        wrapBuffer.add(1);
        wrapBuffer.add(2);

        // Remove one element, moving the internal 'first' pointer
        assertEquals(Integer.valueOf(1), wrapBuffer.get());

        // Add another element; it should occupy the slot freed by the previous get
        wrapBuffer.add(3);

        // The remaining elements should be returned in correct order
        assertEquals(Integer.valueOf(2), wrapBuffer.get());
        assertEquals(Integer.valueOf(3), wrapBuffer.get());

        // Finally, the buffer is empty
        assertNull(wrapBuffer.get());
    }
}
