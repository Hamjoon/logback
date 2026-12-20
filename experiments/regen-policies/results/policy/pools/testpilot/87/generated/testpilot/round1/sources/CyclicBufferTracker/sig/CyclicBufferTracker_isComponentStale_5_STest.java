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

        // 1. A null buffer should be considered stale.
        assertTrue("null buffer must be stale", tracker.callIsComponentStale(null));

        // 2. A freshly created, non‑null buffer should NOT be stale.
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(5);
        // Fill the buffer with a couple of dummy objects to make it non‑empty.
        buffer.add(new Object());
        buffer.add(new Object());

        assertFalse("non‑null buffer must not be stale", tracker.callIsComponentStale(buffer));
    }
}
