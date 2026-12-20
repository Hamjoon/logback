package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_getBufferSize_1_STest {

    @Test
    public void testGetBufferSize() {
        // Arrange: create a tracker and set a known buffer size
        CyclicBufferTracker tracker = new CyclicBufferTracker();
        int expectedSize = 123;
        tracker.setBufferSize(expectedSize);

        // Act: retrieve the buffer size via the method under test
        int actualSize = tracker.getBufferSize();

        // Assert: the returned size must match the one we set
        assertEquals("Buffer size should be the value set via setBufferSize()", expectedSize, actualSize);
    }
}
