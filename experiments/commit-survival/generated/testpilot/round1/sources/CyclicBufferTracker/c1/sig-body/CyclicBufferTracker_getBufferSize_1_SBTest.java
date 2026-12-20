package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_getBufferSize_1_SBTest {

    @Test
    public void testGetBufferSize() {
        // Arrange: create a CyclicBuffer with an arbitrary capacity
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        // The size we want the tracker to report
        int expectedSize = 7;

        // Act: create the tracker with the buffer and the expected size
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>(buffer, expectedSize);

        // Assert: getBufferSize should return the size supplied at construction
        assertEquals("The buffer size reported by the tracker should match the constructor argument",
                     expectedSize, tracker.getBufferSize());
    }
}
