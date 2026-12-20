package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import static org.junit.Assert.*;

public class CyclicBuffer_clear_1_SDTest {

    @Test
    public void testClear() {
        // Create a buffer with capacity 3 and add two elements
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("first");
        buffer.add("second");

        // Verify that the buffer contains the two elements
        assertEquals(2, buffer.length());
        assertEquals("first", buffer.get(0));
        assertEquals("second", buffer.get(1));

        // Clear the buffer
        buffer.clear();

        // After clearing, length must be zero and any get should fail
        assertEquals(0, buffer.length());
        try {
            buffer.get(0);
            fail("Expected IndexOutOfBoundsException after clear");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Adding after clear should work normally
        buffer.add("third");
        assertEquals(1, buffer.length());
        assertEquals("third", buffer.get(0));
    }
}
