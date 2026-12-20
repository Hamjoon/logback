package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_getBufferSize_1_SBTest {

    @Test
    public void testGetBufferSize() {
        // Arrange: create a CyclicBuffer and a tracker with a known size
        int expectedSize = 7;
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(expectedSize);
        // CyclicBufferTracker's constructor only needs the buffer (size is derived from it)
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<>(buffer);

        // Act: retrieve the buffer size from the tracker
        int actualSize = tracker.getBufferSize();

        // Assert: the reported size must match the one supplied at construction
        assertEquals(
                "The buffer size reported by getBufferSize() should match the constructor argument",
                expectedSize,
                actualSize);
    }
}
