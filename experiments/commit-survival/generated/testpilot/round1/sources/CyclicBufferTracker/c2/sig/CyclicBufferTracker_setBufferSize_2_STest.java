package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_setBufferSize_2_STest {

    @Test
    public void testSetBufferSize() {
        // Create a tracker and set an initial buffer size
        CyclicBufferTracker tracker = new CyclicBufferTracker();
        tracker.setBufferSize(5);

        // Obtain a buffer and verify it respects the initial size
        CyclicBuffer<Object> buffer1 = tracker.getOrCreateBuffer("first");
        assertEquals("Initial buffer should have size 5", 5, buffer1.getMaxSize());

        // Change the buffer size on the tracker
        tracker.setBufferSize(10);

        // Existing buffer should have been updated to the new size
        assertEquals("Existing buffer should be updated to size 10", 10, buffer1.getMaxSize());

        // A newly created buffer should also use the new size
        CyclicBuffer<Object> buffer2 = tracker.getOrCreateBuffer("second");
        assertEquals("New buffer should have size 10", 10, buffer2.getMaxSize());
    }
}
