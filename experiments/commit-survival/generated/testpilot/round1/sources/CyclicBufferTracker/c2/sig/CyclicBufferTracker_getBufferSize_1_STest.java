package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_getBufferSize_1_STest {

    @Test
    public void testGetBufferSize() {
        // Arrange: create a tracker with a known buffer size
        int expectedSize = 7;
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<>(expectedSize);

        // Act: retrieve the buffer size via the method under test
        int actualSize = tracker.getBufferSize();

        // Assert: the reported size must match the one supplied at construction
        assertEquals("CyclicBufferTracker should return the buffer size it was constructed with",
                     expectedSize, actualSize);
    }
}
