package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_isComponentStale_5_SBTest {

    @Test
    public void testIsComponentStale() {
        // Create an empty cyclic buffer
        CyclicBuffer<Object> emptyBuffer = new CyclicBuffer<>(3);
        // Create a non‑empty cyclic buffer
        CyclicBuffer<Object> nonEmptyBuffer = new CyclicBuffer<>(3);
        nonEmptyBuffer.add(new Object());

        // Minimal concrete implementation of the abstract tracker.
        // The generic type of CyclicBufferTracker is the type of the
        // CyclicBuffer it tracks, therefore the overridden method must
        // accept a CyclicBuffer, not the buffered element itself.
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<Object>() {
            @Override
            protected String getComponentName(CyclicBuffer<Object> component) {
                return component == null ? "null" : component.toString();
            }
        };

        // The empty buffer should be considered stale
        assertTrue("Empty buffer must be reported as stale", tracker.isComponentStale(emptyBuffer));

        // The buffer that contains at least one element must not be stale
        assertFalse("Non‑empty buffer must not be reported as stale", tracker.isComponentStale(nonEmptyBuffer));
    }
}
