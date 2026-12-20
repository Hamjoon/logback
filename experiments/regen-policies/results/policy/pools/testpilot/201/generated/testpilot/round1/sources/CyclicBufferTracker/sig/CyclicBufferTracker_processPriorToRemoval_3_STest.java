package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_processPriorToRemoval_3_STest {

    /**
     * A concrete subclass that exposes the protected {@code processPriorToRemoval}
     * method for testing.
     */
    private static class TestableTracker extends CyclicBufferTracker<Object> {
        void invokeProcessPriorToRemoval(CyclicBuffer<Object> component) {
            super.processPriorToRemoval(component);
        }
    }

    @Test
    public void testProcessPriorToRemoval() {
        // Arrange: create a cyclic buffer with a small capacity and fill it.
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(3);
        buffer.add("first");
        buffer.add("second");
        assertEquals("Pre‑condition: buffer should contain 2 elements", 2, buffer.getLength());

        // Act: invoke the protected method via the testable subclass.
        TestableTracker tracker = new TestableTracker();
        tracker.invokeProcessPriorToRemoval(buffer);

        // Assert: after processing prior to removal the buffer must be cleared.
        assertEquals("Buffer should be empty after processPriorToRemoval", 0, buffer.getLength());
        // Also verify that subsequent adds work as expected (i.e., the buffer is still functional).
        buffer.add("third");
        assertEquals(1, buffer.getLength());
        assertEquals("third", buffer.get(0));
    }
}
