package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_getMaxSize_4_STest {

    @Test
    public void testGetMaxSize() {
        // Arrange: create a buffer with a known max size
        final int expectedMaxSize = 10;
        CyclicBuffer<String> buffer = new CyclicBuffer<>(expectedMaxSize);

        // Act & Assert: the max size reported by the buffer should match the constructor argument
        assertEquals("Initial max size should be the value passed to the constructor",
                expectedMaxSize, buffer.getMaxSize());

        // Add more elements than the max size to ensure the max size does not change
        for (int i = 0; i < expectedMaxSize * 2; i++) {
            buffer.add("msg-" + i);
        }

        // Verify that getMaxSize still returns the original value after overflow handling
        assertEquals("Max size should remain constant after adding elements",
                expectedMaxSize, buffer.getMaxSize());
    }
}
