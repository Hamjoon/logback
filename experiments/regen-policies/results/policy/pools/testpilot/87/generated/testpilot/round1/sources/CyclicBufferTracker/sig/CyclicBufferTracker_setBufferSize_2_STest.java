// Use this package and copy the imports your test needs.
package ch.qos.logback.core.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_setBufferSize_2_STest {

    @Test
    public void testSetBufferSize() {
        // Create a tracker with an initial buffer size of 5
        CyclicBufferTracker tracker = new CyclicBufferTracker(5);

        // Obtain the first buffer and verify its max size
        CyclicBuffer<?> buffer1 = tracker.getOrCreate();
        assertEquals("Initial buffer max size should be 5", 5, buffer1.getMaxSize());

        // Change the buffer size to 8
        tracker.setBufferSize(8);

        // Obtain a buffer after the size change
        CyclicBuffer<?> buffer2 = tracker.getOrCreate();

        // Verify that the new buffer reflects the updated size
        assertEquals("Buffer max size after setBufferSize should be 8", 8, buffer2.getMaxSize());

        // Verify that the tracker itself reports the new size
        assertEquals("Tracker's bufferSize should be updated to 8", 8, tracker.getBufferSize());

        // The buffer instance may be the same or a new one; in either case its max size must be 8
        assertEquals("Newly obtained buffer must have max size 8", 8, buffer2.getMaxSize());
    }
}
