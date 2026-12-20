package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link CyclicBufferTracker#setBufferSize(int)}.
 *
 * The original test used {@code ch.qos.logback.classic.spi.ILoggingEvent},
 * which is not available in the core module. This version avoids that
 * dependency by working directly with the {@link CyclicBuffer} instance
 * via reflection and does not attempt to add events to the tracker.
 */
public class CyclicBufferTracker_setBufferSize_2_STest {

    @Test
    public void testSetBufferSize() throws Exception {
        // create the tracker and set an initial size
        CyclicBufferTracker tracker = new CyclicBufferTracker();
        tracker.setBufferSize(3);

        // obtain the private CyclicBuffer field via reflection
        Field cbField = CyclicBufferTracker.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Object> buffer = (CyclicBuffer<Object>) cbField.get(tracker);

        // verify the buffer was created with the requested size
        assertEquals("Initial buffer size should be 3", 3, buffer.getMaxSize());

        // increase the buffer size and verify the new size and that the buffer is cleared
        tracker.setBufferSize(5);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Object> bufferAfterIncrease = (CyclicBuffer<Object>) cbField.get(tracker);
        assertEquals("Buffer size should be updated to 5", 5, bufferAfterIncrease.getMaxSize());
        assertEquals("Buffer should be cleared after size change", 0, bufferAfterIncrease.length());

        // decrease the buffer size and verify the new size
        tracker.setBufferSize(2);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Object> bufferAfterDecrease = (CyclicBuffer<Object>) cbField.get(tracker);
        assertEquals("Buffer size should be updated to 2", 2, bufferAfterDecrease.getMaxSize());
    }
}
