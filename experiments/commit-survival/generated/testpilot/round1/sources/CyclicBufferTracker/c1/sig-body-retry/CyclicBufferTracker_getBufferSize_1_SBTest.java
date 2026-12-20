package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_getBufferSize_1_SBTest {

    @Test
    public void testGetBufferSize() {
        // Arrange: create a CyclicBuffer with a known capacity
        int capacity = 10;
        CyclicBuffer<String> buffer = new CyclicBuffer<>(capacity);

        // Act: create the tracker – the constructor only takes the buffer
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>(buffer);

        // Assert: the tracker should report the same size as the buffer's capacity
        assertEquals(
                "The buffer size reported by the tracker should match the buffer capacity",
                capacity,
                tracker.getBufferSize()
        );
    }
}
