package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_getMaxSize_4_SBTest {

    @Test
    public void testGetMaxSize() {
        // Arrange: create a buffer with a known max size
        int expectedMaxSize = 7;
        CyclicBuffer<String> buffer = new CyclicBuffer<>(expectedMaxSize);

        // Act & Assert: the max size reported by the buffer should match the constructor argument
        assertEquals("Initial max size should be the value passed to the constructor",
                expectedMaxSize, buffer.getMaxSize());

        // Add more elements than the max size to trigger the cyclic behaviour
        for (int i = 0; i < 15; i++) {
            buffer.add("msg-" + i);
        }

        // The max size must remain unchanged after adding elements
        assertEquals("Max size must stay constant after adding elements",
                expectedMaxSize, buffer.getMaxSize());
    }
}
