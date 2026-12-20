package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_getMaxSize_4_SBTest {

    @Test
    public void testGetMaxSize() {
        // Arrange: create a buffer with a known max size
        final int expectedMaxSize = 10;
        CyclicBuffer<String> buffer = new CyclicBuffer<>(expectedMaxSize);

        // Act & Assert: the max size reported by the buffer should match the constructor argument
        assertEquals("Initial max size should be the value supplied to the constructor",
                expectedMaxSize, buffer.getMaxSize());

        // Add more elements than the max size to ensure the max size does not change
        for (int i = 0; i < expectedMaxSize + 5; i++) {
            buffer.add("msg-" + i);
        }

        // The max size should remain unchanged after adding elements
        assertEquals("Max size should remain constant after adding elements",
                expectedMaxSize, buffer.getMaxSize());
    }
}
