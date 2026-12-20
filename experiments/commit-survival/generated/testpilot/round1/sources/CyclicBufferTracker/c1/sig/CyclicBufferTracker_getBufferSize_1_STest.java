package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_getBufferSize_1_STest {

    @Test
    public void testGetBufferSize() {
        // Arrange: create a tracker with a known buffer size
        int expectedSize = 128;
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<>(expectedSize);

        // Act & Assert: the reported size must be the one supplied at construction
        assertEquals("Buffer size should match the initialized value",
                     expectedSize, tracker.getBufferSize());

        // Additional sanity check: the underlying CyclicBuffer should be created
        // with the same maximum size.
        CyclicBuffer<Object> buffer = tracker.getOrCreate();
        assertNotNull("CyclicBuffer should be created", buffer);
        assertEquals("CyclicBuffer max size should match tracker buffer size",
                     expectedSize, buffer.getMaxSize());
    }
}
