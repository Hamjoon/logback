package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_isComponentStale_5_STest {

    /**
     * Concrete subclass that makes the protected {@code isComponentStale}
     * method visible for testing.
     */
    private static class TestTracker extends CyclicBufferTracker<String> {
        public boolean exposeIsComponentStale(CyclicBuffer<String> buf) {
            return super.isComponentStale(buf);
        }
    }

    /**
     * Verifies the behaviour of {@link CyclicBufferTracker#isComponentStale(CyclicBuffer)}.
     * <p>
     * The method is expected to return {@code true} when the supplied buffer is {@code null}
     * or contains no elements, and {@code false} when the buffer holds at least one element.
     * </p>
     */
    @Test
    public void testIsComponentStale() {
        // 1. Null buffer – should be considered stale.
        TestTracker tracker = new TestTracker();
        assertTrue("Null buffer must be reported as stale", tracker.exposeIsComponentStale(null));

        // 2. Empty buffer – should be considered stale.
        CyclicBuffer<String> emptyBuffer = new CyclicBuffer<>(3);
        assertTrue("Empty buffer must be reported as stale", tracker.exposeIsComponentStale(emptyBuffer));

        // 3. Buffer with a single element – must not be stale.
        CyclicBuffer<String> nonEmptyBuffer = new CyclicBuffer<>(3);
        nonEmptyBuffer.add("first event");
        assertFalse("Buffer with elements must not be reported as stale", tracker.exposeIsComponentStale(nonEmptyBuffer));

        // 4. Buffer that becomes empty after removal – still stale.
        // (CyclicBuffer does not provide a remove operation, but we can simulate by creating a new empty buffer.)
        CyclicBuffer<String> clearedBuffer = new CyclicBuffer<>(3);
        assertTrue("Cleared (new) buffer must be reported as stale", tracker.exposeIsComponentStale(clearedBuffer));
    }
}
