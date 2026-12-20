package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link CyclicBufferTracker#setBufferSize(int)}.
 *
 * The test verifies that the internal {@link CyclicBuffer}'s maximum size
 * reflects the value supplied to {@code setBufferSize}.  The test
 * exercises the method both before and after the tracker has been started,
 * because the tracker creates the buffer lazily on the first {@code add}
 * operation.
 */
public class CyclicBufferTracker_setBufferSize_2_SBTest {

    @Test
    public void testSetBufferSize() throws Exception {
        // Create a fresh tracker
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<>();

        // --------------------------------------------------------------------
        // 1. Set the buffer size before the tracker is started.
        // --------------------------------------------------------------------
        tracker.setBufferSize(5);
        // Trigger lazy creation of the internal CyclicBuffer by adding an element
        tracker.add(new Object());

        // Access the private 'buffer' field via reflection
        Field bufferField = CyclicBufferTracker.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Object> buffer = (CyclicBuffer<Object>) bufferField.get(tracker);
        assertNotNull("CyclicBuffer should have been created after first add()", buffer);
        assertEquals("Initial buffer size should be 5", 5, buffer.getMaxSize());

        // --------------------------------------------------------------------
        // 2. Change the buffer size after the tracker has been started.
        // --------------------------------------------------------------------
        tracker.setBufferSize(3);
        // The existing buffer should have its max size updated
        assertEquals("Buffer size should be updated to 3", 3, buffer.getMaxSize());

        // --------------------------------------------------------------------
        // 3. Verify that the buffer respects the new size when elements are added.
        // --------------------------------------------------------------------
        // Add four dummy objects; only the last three should be retained.
        for (int i = 0; i < 4; i++) {
            buffer.add(new Object());
        }
        assertEquals("Buffer should contain exactly 3 elements after overflow", 3, buffer.length());
    }
}
