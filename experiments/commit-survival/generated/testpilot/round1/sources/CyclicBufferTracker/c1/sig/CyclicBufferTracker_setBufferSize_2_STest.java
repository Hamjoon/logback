package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link CyclicBufferTracker#setBufferSize(int)}.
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
        CyclicBuffer<ILoggingEvent> buffer = (CyclicBuffer<ILoggingEvent>) cbField.get(tracker);

        // verify the buffer was created with the requested size
        assertEquals("Initial buffer size should be 3", 3, buffer.getMaxSize());

        // add a mock logging event and verify it is stored
        ILoggingEvent mockEvent = Mockito.mock(ILoggingEvent.class);
        tracker.add(mockEvent);
        assertEquals("Buffer should contain one event after add", 1, buffer.length());

        // increase the buffer size and verify the new size and that the buffer is cleared
        tracker.setBufferSize(5);
        @SuppressWarnings("unchecked")
        CyclicBuffer<ILoggingEvent> bufferAfterIncrease = (CyclicBuffer<ILoggingEvent>) cbField.get(tracker);
        assertEquals("Buffer size should be updated to 5", 5, bufferAfterIncrease.getMaxSize());
        assertEquals("Buffer should be cleared after size change", 0, bufferAfterIncrease.length());

        // decrease the buffer size and verify the new size
        tracker.setBufferSize(2);
        @SuppressWarnings("unchecked")
        CyclicBuffer<ILoggingEvent> bufferAfterDecrease = (CyclicBuffer<ILoggingEvent>) cbField.get(tracker);
        assertEquals("Buffer size should be updated to 2", 2, bufferAfterDecrease.getMaxSize());
    }
}
