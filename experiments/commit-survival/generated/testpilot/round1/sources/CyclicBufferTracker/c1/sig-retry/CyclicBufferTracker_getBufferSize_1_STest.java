package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferTracker_getBufferSize_1_STest {

    @Test
    public void testGetBufferSize() {
        // Arrange: define the expected buffer size
        int expectedSize = 128;

        // The tracker can be instantiated with a no‑arg constructor
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<>();

        // Act: create (or retrieve) a CyclicBuffer with a given name and size
        CyclicBuffer<Object> buffer = tracker.getOrCreate("testBuffer", expectedSize);

        // Assert: the tracker should now report the size we supplied
        assertEquals("Buffer size should match the initialized value",
                     expectedSize, tracker.getBufferSize());

        // Additional sanity check: the underlying CyclicBuffer must have the same max size
        assertNotNull("CyclicBuffer should be created", buffer);
        assertEquals("CyclicBuffer max size should match tracker buffer size",
                     expectedSize, buffer.getMaxSize());
    }
}
