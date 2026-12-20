package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_isComponentStale_5_STest {

    /**
     * Subclass that makes the protected {@code isComponentStale} method
     * accessible for testing.
     */
    private static class TestTracker extends CyclicBufferTracker<Object> {
        boolean callIsComponentStale(CyclicBuffer<Object> buffer) {
            return super.isComponentStale(buffer);
        }
    }

    @Test
    public void testIsComponentStale() {
        TestTracker tracker = new TestTracker();

        // 1. A null buffer should NOT be considered stale (per Logback's implementation).
        assertFalse("null buffer must not be stale", tracker.callIsComponentStale(null));

        // 2. An empty buffer should be considered stale.
        CyclicBuffer<Object> emptyBuffer = new CyclicBuffer<>(5);
        assertTrue("empty buffer must be stale", tracker.callIsComponentStale(emptyBuffer));

        // 3. A freshly created, non‑null buffer that contains elements should NOT be stale.
        CyclicBuffer<Object> nonEmptyBuffer = new CyclicBuffer<>(5);
        nonEmptyBuffer.add(new Object());
        nonEmptyBuffer.add(new Object());
        assertFalse("non‑null, non‑empty buffer must not be stale", tracker.callIsComponentStale(nonEmptyBuffer));
    }
}
