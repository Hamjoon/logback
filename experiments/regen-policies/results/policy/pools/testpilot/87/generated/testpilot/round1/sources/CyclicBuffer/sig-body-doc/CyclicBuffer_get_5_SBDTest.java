package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_5_SBDTest {

    @Test
    public void testGet() {
        // Create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Getting from an empty buffer should return null
        assertNull("Empty buffer should return null on get()", buffer.get());

        // Fill the buffer
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");

        // The buffer is now full; get should return elements in FIFO order
        assertEquals("first", buffer.get());
        assertEquals(2, buffer.length());

        assertEquals("second", buffer.get());
        assertEquals(1, buffer.length());

        // Add more elements to test wrap‑around behaviour
        buffer.add("fourth");
        buffer.add("fifth");
        // At this point the buffer holds: "third", "fourth", "fifth"
        assertEquals("third", buffer.get());
        assertEquals("fourth", buffer.get());
        assertEquals("fifth", buffer.get());

        // After all elements have been removed, get should again return null
        assertNull("Buffer should be empty after removing all elements", buffer.get());
    }
}
