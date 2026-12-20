package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the protected {@code processPriorToRemoval} method of {@link CyclicBufferTracker}.
 * The method is expected to clear the supplied {@link CyclicBuffer}.
 */
public class CyclicBufferTracker_processPriorToRemoval_3_STest {

    /**
     * Simple concrete subclass that exposes the protected method for testing.
     */
    private static class ExposedTracker extends CyclicBufferTracker<Object> {
        void invokeProcessPriorToRemoval(CyclicBuffer<Object> buffer) {
            // call the protected method in the superclass
            super.processPriorToRemoval(buffer);
        }
    }

    @Test
    public void testProcessPriorToRemoval() {
        // Arrange: create a cyclic buffer with a few elements
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(5);
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");
        assertEquals("Pre‑condition: buffer should contain 3 elements", 3, buffer.length());

        // Act: invoke the protected method via the exposed subclass
        ExposedTracker tracker = new ExposedTracker();
        tracker.invokeProcessPriorToRemoval(buffer);

        // Assert: the buffer must be cleared (length becomes 0)
        assertEquals("After processPriorToRemoval the buffer must be empty", 0, buffer.length());
    }
}
