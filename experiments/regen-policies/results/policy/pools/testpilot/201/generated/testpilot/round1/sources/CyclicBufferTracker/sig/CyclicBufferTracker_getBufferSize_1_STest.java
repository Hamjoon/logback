package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_getBufferSize_1_STest {

    @Test
    public void testGetBufferSize() {
        // Create a tracker with the default configuration
        CyclicBufferTracker tracker = new CyclicBufferTracker();

        // The default buffer size in Logback is 256 (as defined in the source code)
        int defaultSize = tracker.getBufferSize();
        assertEquals("Default buffer size should be 256", 256, defaultSize);

        // Change the buffer size and verify that the getter reflects the new value
        tracker.setBufferSize(42);
        assertEquals("Buffer size should reflect the value set via setBufferSize()", 42, tracker.getBufferSize());

        // Set another value to ensure the getter continues to work after multiple changes
        tracker.setBufferSize(128);
        assertEquals("Buffer size should update correctly after a second set", 128, tracker.getBufferSize());
    }
}
