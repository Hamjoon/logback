package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_5_STest {

    @Test
    public void testGet() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // When the buffer is empty, get() should return null
        assertNull("Empty buffer should return null", buffer.get());

        // Add first element and verify get()
        buffer.add("first");
        assertEquals("After adding first element, get() should return it", "first", buffer.get());

        // Add second element and verify get()
        buffer.add("second");
        assertEquals("After adding second element, get() should return the most recent", "second", buffer.get());

        // Add third element and verify get()
        buffer.add("third");
        assertEquals("After filling the buffer, get() should return the most recent", "third", buffer.get());

        // Add fourth element, causing the buffer to wrap around (capacity is 3)
        buffer.add("fourth");
        assertEquals("After wrap‑around, get() should still return the most recent element", "fourth", buffer.get());

        // The buffer now contains "second", "third", "fourth"
        // Verify that get() still returns the last added element
        buffer.add("fifth");
        assertEquals("After another wrap‑around, get() should return the newest element", "fifth", buffer.get());
    }
}
