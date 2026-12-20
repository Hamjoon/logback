package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_isComponentStale_5_STest {

    /**
     * A thin subclass that makes the protected {@code isComponentStale}
     * method visible to the test.
     */
    private static class TestableTracker extends CyclicBufferTracker {
        <E> boolean isStale(CyclicBuffer<E> buffer) {
            return super.isComponentStale(buffer);
        }
    }

    @Test
    public void testIsComponentStale() {
        TestableTracker tracker = new TestableTracker();

        // 1. An empty cyclic buffer should be considered stale.
        CyclicBuffer<Object> emptyBuffer = new CyclicBuffer<>(3);
        assertTrue("Empty buffer must be reported as stale", tracker.isStale(emptyBuffer));

        // 2. After adding an element the buffer is no longer stale.
        CyclicBuffer<Object> nonEmptyBuffer = new CyclicBuffer<>(3);
        nonEmptyBuffer.add(new Object());
        assertFalse("Buffer with recent data must not be reported as stale", tracker.isStale(nonEmptyBuffer));
    }
}
