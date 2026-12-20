package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_5_STest {

    @Test
    public void testGet() {
        // Create a cyclic buffer and explicitly set its maximum size to 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>();
        buffer.setMaxSize(3);

        // When the buffer is empty, get() should return null
        assertNull("Empty buffer should return null", buffer.get());

        // Add first element and verify get() returns it
        buffer.add("first");
        assertEquals("Most recent element should be 'first'", "first", buffer.get());

        // Add second element and verify get() returns it
        buffer.add("second");
        assertEquals("Most recent element should be 'second'", "second", buffer.get());

        // Add third element (fills the buffer) and verify get() returns it
        buffer.add("third");
        assertEquals("Most recent element should be 'third'", "third", buffer.get());

        // Add fourth element, which overwrites the oldest ('first')
        buffer.add("fourth");
        // get() must still return the most recent element ('fourth')
        assertEquals("Most recent element should be 'fourth' after overflow", "fourth", buffer.get());

        // Ensure that the buffer still holds three elements and the most recent is correct
        assertEquals("Buffer length should stay at its max size", 3, buffer.length());
        assertEquals("Element at index 0 (oldest after overflow) should be 'second'",
                "second", buffer.get(0));
        assertEquals("Element at index 1 should be 'third'",
                "third", buffer.get(1));
        assertEquals("Element at index 2 (most recent) should be 'fourth'",
                "fourth", buffer.get(2));
    }
}
