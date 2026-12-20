package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_processPriorToRemoval_3_SBTest {

    /**
     * A concrete subclass of {@link CyclicBufferTracker} that does not add any extra behaviour.
     * It exists only so that we can instantiate the tracker in the test.
     */
    private static class TestTracker<E> extends CyclicBufferTracker<E> {
        // No additional implementation required.
    }

    @Test
    public void testProcessPriorToRemoval() {
        // Arrange: create a tracker and a cyclic buffer with a few elements.
        TestTracker<String> tracker = new TestTracker<>();
        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);
        buffer.add("first");
        buffer.add("second");
        assertEquals("Pre‑condition: buffer should contain 2 elements", 2, buffer.length());

        // Act: invoke the protected method (accessible because the test class is in the same package).
        tracker.processPriorToRemoval(buffer);

        // Assert: the buffer must be cleared.
        assertEquals("After processPriorToRemoval the buffer must be empty", 0, buffer.length());
        // Also verify that get returns null for any index (behaviour of clear()).
        assertNull("Cleared buffer should return null for index 0", buffer.get(0));
    }
}
