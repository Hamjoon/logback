package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_getBufferSize_1_SBTest {

    @Test
    public void testGetBufferSize() {
        // Arrange: create a tracker and set a known buffer size
        int expectedSize = 42;
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(expectedSize);

        // Act: retrieve the buffer size via the method under test
        int actualSize = tracker.getBufferSize();

        // Assert: the returned size matches the one we set
        assertEquals("CyclicBufferTracker should return the buffer size it was set to",
                     expectedSize, actualSize);
    }
}
