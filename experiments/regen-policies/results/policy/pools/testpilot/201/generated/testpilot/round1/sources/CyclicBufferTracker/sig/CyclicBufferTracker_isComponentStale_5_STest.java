package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_isComponentStale_5_STest {

    /**
     * A concrete subclass that makes the protected {@code isComponentStale}
     * method publicly accessible for testing.
     */
    private static class ExposedTracker extends CyclicBufferTracker {
        @Override
        public boolean isComponentStale(CyclicBuffer<?> eCyclicBuffer) {
            // delegate to the protected implementation in the superclass
            return super.isComponentStale(eCyclicBuffer);
        }
    }

    @Test
    public void testIsComponentStale() {
        // Create a tracker instance that exposes the protected method
        ExposedTracker tracker = new ExposedTracker();

        // Create an empty cyclic buffer (capacity 3 is arbitrary)
        CyclicBuffer<String> emptyBuffer = new CyclicBuffer<>(3);
        // An empty buffer should be considered stale
        assertTrue("Empty buffer must be reported as stale", tracker.isComponentStale(emptyBuffer));

        // Add a single element – now the buffer is not empty
        emptyBuffer.add("first");
        // The buffer should no longer be considered stale
        assertFalse("Non‑empty buffer must not be reported as stale", tracker.isComponentStale(emptyBuffer));

        // Remove the element by clearing the buffer (CyclicBuffer does not have a clear method,
        // so we create a new empty buffer to simulate the stale state again)
        CyclicBuffer<String> clearedBuffer = new CyclicBuffer<>(3);
        assertTrue("Re‑created empty buffer must be reported as stale", tracker.isComponentStale(clearedBuffer));
    }
}
