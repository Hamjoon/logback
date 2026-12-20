package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.List;

/**
 * Tests the protected {@code processPriorToRemoval} implementation of
 * {@link CyclicBufferTracker}. The method should clear the supplied
 * {@link CyclicBuffer}.
 */
public class CyclicBufferTracker_processPriorToRemoval_3_SBTest {

    /**
     * Minimal concrete subclass that exposes the protected method for testing.
     */
    private static class DummyTracker extends CyclicBufferTracker<String> {

        // The abstract methods of CyclicBufferTracker are implemented as no‑ops
        // because they are not needed for this test.

        @Override
        public void add(String e) {
            // no‑op
        }

        @Override
        public String get() {
            return null;
        }

        @Override
        public List<String> getAll() {
            return Collections.emptyList();
        }

        @Override
        public void clear() {
            // no‑op
        }

        /** Exposes the protected method for the test. */
        public void invokeProcessPriorToRemoval(CyclicBuffer<String> buffer) {
            super.processPriorToRemoval(buffer);
        }
    }

    @Test
    public void testProcessPriorToRemoval() {
        // Create a cyclic buffer with capacity 5 and add a couple of elements.
        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);
        buffer.add("first");
        buffer.add("second");

        // Verify that the buffer is not empty before the call.
        assertEquals("Buffer should contain 2 elements before removal", 2, buffer.length());

        // Use the dummy tracker to invoke the protected method.
        DummyTracker tracker = new DummyTracker();
        tracker.invokeProcessPriorToRemoval(buffer);

        // After processing, the buffer must be cleared.
        assertEquals("Buffer should be empty after processPriorToRemoval", 0, buffer.length());
    }
}
