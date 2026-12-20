package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_clear_1_SBTest {

    @Test
    public void testClear() {
        // Create a buffer with a capacity of 3 and add two elements.
        CyclicBuffer<String> buffer = new CyclicBuffer<String>(3);
        buffer.add("first");
        buffer.add("second");

        // Verify that the buffer reports the correct length before clearing.
        assertEquals("Buffer length should be 2 before clear()", 2, buffer.length());
        assertEquals("First element should be 'first'", "first", buffer.get(0));
        assertEquals("Second element should be 'second'", "second", buffer.get(1));

        // Clear the buffer.
        buffer.clear();

        // After clear, the length must be zero and any get operation should return null.
        assertEquals("Buffer length should be 0 after clear()", 0, buffer.length());
        assertNull("Getting element 0 after clear should return null", buffer.get(0));
        assertNull("Getting element 1 after clear should return null", buffer.get(1));

        // Adding new elements after clear should work as if the buffer were new.
        buffer.add("third");
        assertEquals("Buffer length should be 1 after adding post‑clear", 1, buffer.length());
        assertEquals("First element after re‑adding should be 'third'", "third", buffer.get(0));
    }
}
