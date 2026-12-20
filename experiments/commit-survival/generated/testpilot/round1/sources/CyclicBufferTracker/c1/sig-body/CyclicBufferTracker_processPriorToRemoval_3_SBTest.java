package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_processPriorToRemoval_3_SBTest {

    @Test
    public void testProcessPriorToRemoval() {
        // Arrange: create a cyclic buffer with a few elements
        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");
        assertEquals("pre‑condition: buffer should contain 3 elements", 3, buffer.length());

        // Act: invoke the protected method that should clear the buffer
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        // The test class is in the same package, so the protected method is accessible
        tracker.processPriorToRemoval(buffer);

        // Assert: the buffer must be empty after processing
        assertEquals("buffer should be cleared by processPriorToRemoval", 0, buffer.length());
        // Additionally verify that subsequent add works as expected (optional sanity check)
        buffer.add("new");
        assertEquals(1, buffer.length());
        assertEquals("new", buffer.get(0));
    }
}
