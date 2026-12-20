package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_processPriorToRemoval_3_STest {

    /**
     * A concrete subclass that simply exposes the protected {@code processPriorToRemoval}
     * method so that it can be invoked from the test.
     */
    private static class ExposedTracker extends CyclicBufferTracker<Object> {
        void invokeProcessPriorToRemoval(CyclicBuffer<Object> buffer) {
            // call the protected method in the superclass
            super.processPriorToRemoval(buffer);
        }
    }

    @Test
    public void testProcessPriorToRemoval() {
        // Arrange: create a cyclic buffer and fill it with a few elements
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(3);
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");

        // sanity‑check that the buffer is indeed populated
        assertEquals("pre‑condition: buffer should contain 3 elements", 3, buffer.length());

        // Create the tracker instance that will invoke the protected method
        ExposedTracker tracker = new ExposedTracker();

        // Act: invoke the method under test
        tracker.invokeProcessPriorToRemoval(buffer);

        // Assert: the default implementation of processPriorToRemoval clears the buffer,
        // therefore the buffer's length must be zero after processing.
        assertEquals("buffer length should be zero after default processing",
                     0, buffer.length());

        // Also verify that the buffer reports being empty.
        assertTrue("buffer should be empty after default processing", buffer.isEmpty());
    }
}
