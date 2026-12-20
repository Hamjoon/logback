package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_getMaxSize_4_STest {

    @Test
    public void testGetMaxSize() {
        // Create a CyclicBuffer with a known maximum size
        int expectedMaxSize = 7;
        CyclicBuffer<Integer> buffer = new CyclicBuffer<>(expectedMaxSize);

        // Verify that getMaxSize() returns the size supplied at construction
        assertEquals("Initial max size should match the constructor argument", 
                     expectedMaxSize, buffer.getMaxSize());

        // Add a few elements and ensure the max size does not change
        buffer.add(10);
        buffer.add(20);
        buffer.add(30);
        assertEquals("Max size should remain unchanged after adding elements", 
                     expectedMaxSize, buffer.getMaxSize());

        // Fill the buffer to its capacity and verify the max size again
        for (int i = 0; i < expectedMaxSize - 3; i++) {
            buffer.add(i);
        }
        assertEquals("Max size should still be unchanged after filling the buffer", 
                     expectedMaxSize, buffer.getMaxSize());
    }
}
