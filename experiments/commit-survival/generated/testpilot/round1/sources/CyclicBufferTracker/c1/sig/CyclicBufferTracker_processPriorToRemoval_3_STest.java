package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_processPriorToRemoval_3_STest {

    @Test
    public void testProcessPriorToRemoval() {
        // Create a cyclic buffer with a capacity of 5 and fill it with three elements.
        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");

        // Verify that the buffer really contains the three elements.
        assertEquals("Pre‑condition: buffer should contain 3 elements", 3, buffer.length());

        // Instantiate the tracker.  The class is in the same package, so we can call the
        // protected method directly.
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // Invoke the method under test.  It is expected to clear the buffer before it is
        // removed from the tracker.
        tracker.processPriorToRemoval(buffer);

        // After processing, the buffer must be empty (length == 0).
        assertEquals("Buffer should be cleared by processPriorToRemoval", 0, buffer.length());
    }
}
