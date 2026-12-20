package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_5_SDTest {

    @Test
    public void testGet() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");

        // The first call to get() should return the oldest element ("first")
        String first = buffer.get();
        assertEquals("first", first);
        // After removing one element, length should be 2
        assertEquals(2, buffer.length());

        // The second call should return "second"
        String second = buffer.get();
        assertEquals("second", second);
        assertEquals(1, buffer.length());

        // The third call should return "third"
        String third = buffer.get();
        assertEquals("third", third);
        assertEquals(0, buffer.length());

        // The buffer is now empty; further calls should return null
        assertNull(buffer.get());
        assertEquals(0, buffer.length());
    }
}
