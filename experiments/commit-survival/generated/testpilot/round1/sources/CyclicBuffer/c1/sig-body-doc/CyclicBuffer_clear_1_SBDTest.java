package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_clear_1_SBDTest {

    @Test
    public void testClear() {
        // Create a buffer with capacity 3 and fill it
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");

        // Verify that the buffer is full and contains the expected elements
        assertEquals(3, buffer.getLength());
        assertEquals("first", buffer.get(0));
        assertEquals("second", buffer.get(1));
        assertEquals("third", buffer.get(2));

        // Clear the buffer
        buffer.clear();

        // After clearing, length must be zero and any access should fail
        assertEquals(0, buffer.getLength());
        try {
            buffer.get(0);
            fail("Expected IndexOutOfBoundsException after clear()");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Adding new elements after clear should work from the start of the buffer
        buffer.add("new");
        assertEquals(1, buffer.getLength());
        assertEquals("new", buffer.get(0));
    }
}
