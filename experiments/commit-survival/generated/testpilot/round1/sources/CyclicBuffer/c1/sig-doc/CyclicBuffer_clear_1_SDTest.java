package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import static org.junit.Assert.*;

public class CyclicBuffer_clear_1_SDTest {

    @Test
    public void testClear() {
        // Create a buffer with capacity 5
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(5);

        // Fill the buffer with three distinct objects
        Object first = new Object();
        Object second = new Object();
        Object third = new Object();

        buffer.add(first);
        buffer.add(second);
        buffer.add(third);

        // Verify that the buffer reports the correct length before clearing
        assertEquals("Buffer length should be 3 before clear()", 3, buffer.length());

        // Verify that the stored elements are retrievable
        assertSame(first, buffer.get(0));
        assertSame(second, buffer.get(1));
        assertSame(third, buffer.get(2));

        // Invoke clear()
        buffer.clear();

        // After clear, length must be reset to 0
        assertEquals("Buffer length should be 0 after clear()", 0, buffer.length());

        // Accessing any index should now return null (the contract of CyclicBuffer)
        assertNull("Element at index 0 should be null after clear()", buffer.get(0));
        assertNull("Element at index 1 should be null after clear()", buffer.get(1));

        // The buffer must be reusable – add a new element and verify normal behaviour
        Object fourth = new Object();
        buffer.add(fourth);
        assertEquals("Buffer length should be 1 after adding post‑clear", 1, buffer.length());
        assertSame(fourth, buffer.get(0));
    }
}
