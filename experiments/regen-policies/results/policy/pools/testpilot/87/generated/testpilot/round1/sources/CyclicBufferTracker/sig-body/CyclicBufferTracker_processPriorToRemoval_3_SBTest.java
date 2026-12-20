package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_processPriorToRemoval_3_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code processPriorToRemoval}
     * method for testing.
     */
    private static class TestTracker extends CyclicBufferTracker<String> {
        void invokeProcessPriorToRemoval(CyclicBuffer<String> component) {
            // call the protected method defined in CyclicBufferTracker
            super.processPriorToRemoval(component);
        }
    }

    @Test
    public void testProcessPriorToRemoval() {
        // Arrange: create a cyclic buffer with a few elements
        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);
        buffer.add("first");
        buffer.add("second");
        assertEquals("pre‑condition: buffer should contain 2 elements", 2, buffer.length());

        // Act: invoke the protected method via the test subclass
        TestTracker tracker = new TestTracker();
        tracker.invokeProcessPriorToRemoval(buffer);

        // Assert: the buffer must be cleared
        assertEquals("buffer should be empty after processPriorToRemoval", 0, buffer.length());
        // Additionally, ensure that calling get on any index returns null (clear semantics)
        assertNull("first element should be null after clear", buffer.get(0));
        assertNull("second element should be null after clear", buffer.get(1));
    }
}
