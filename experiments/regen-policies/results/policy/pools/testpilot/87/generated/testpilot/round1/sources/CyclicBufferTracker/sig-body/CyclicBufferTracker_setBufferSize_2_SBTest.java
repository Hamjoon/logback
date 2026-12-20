package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link CyclicBufferTracker#setBufferSize(int)}.
 * The test verifies that the buffer size is updated and that the
 * underlying {@link CyclicBuffer} respects the new size.
 */
public class CyclicBufferTracker_setBufferSize_2_SBTest {

    @Test
    public void testSetBufferSize() {
        // Create a tracker for generic Object events
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<>();

        // Change the buffer size to a known value
        int newSize = 3;
        tracker.setBufferSize(newSize);

        // Verify that the getter reflects the new size
        assertEquals("Buffer size should be updated by setBufferSize()", newSize, tracker.getBufferSize());

        // Fill the buffer with more elements than the size to ensure truncation works
        for (int i = 0; i < 5; i++) {
            tracker.add("event-" + i);
        }

        // Retrieve a copy of the buffered events
        List<Object> events = tracker.getCopyOfEvents();

        // The buffer should contain only the most recent 'newSize' elements
        assertEquals("Buffer should contain exactly the configured number of elements",
                newSize, events.size());

        // Verify that the retained elements are the last ones added
        assertEquals("event-2", events.get(0));
        assertEquals("event-3", events.get(1));
        assertEquals("event-4", events.get(2));
    }
}
