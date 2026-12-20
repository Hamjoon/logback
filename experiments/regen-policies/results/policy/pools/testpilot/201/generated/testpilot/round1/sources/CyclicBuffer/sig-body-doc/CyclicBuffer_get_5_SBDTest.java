package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_5_SBDTest {

    @Test
    public void testGet() {
        // Create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");

        // The first call to get() should return the oldest element ("first")
        assertEquals("first", buffer.get());

        // The second call should return the next oldest ("second")
        assertEquals("second", buffer.get());

        // Add another element after two removals; buffer now contains "third" and "fourth"
        buffer.add("fourth");

        // The next get should return "third"
        assertEquals("third", buffer.get());

        // Followed by "fourth"
        assertEquals("fourth", buffer.get());

        // The buffer is now empty; further get() calls should return null
        assertNull(buffer.get());
        assertNull(buffer.get());
    }
}
