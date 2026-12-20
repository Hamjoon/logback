package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link CyclicBufferTracker#setBufferSize(int)}.
 * The test verifies that the buffer size is updated and that the
 * underlying {@link CyclicBuffer} respects the new size.
 *
 * The original test used {@code tracker.add(...)} and
 * {@code tracker.getCopyOfEvents()}, which are not part of the public API
 * of {@link CyclicBufferTracker} in the version used for the kata.
 * To keep the test valid we interact with the internal {@link CyclicBuffer}
 * via reflection.
 */
public class CyclicBufferTracker_setBufferSize_2_SBTest {

    @Test
    public void testSetBufferSize() throws Exception {
        // Create a tracker for generic Object events
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<>();

        // Change the buffer size to a known value
        int newSize = 3;
        tracker.setBufferSize(newSize);

        // Verify that the getter reflects the new size
        assertEquals("Buffer size should be updated by setBufferSize()", newSize, tracker.getBufferSize());

        // -----------------------------------------------------------------
        // Access the private CyclicBuffer field via reflection.
        // This is necessary because the public API does not expose
        // add(...) or getCopyOfEvents(...).
        // -----------------------------------------------------------------
        Field bufferField = CyclicBufferTracker.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        Object buffer = bufferField.get(tracker);
        Class<?> bufferClass = buffer.getClass();

        // Add events directly to the underlying buffer
        Method addMethod = bufferClass.getMethod("add", Object.class);
        for (int i = 0```java
package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link CyclicBufferTracker#setBufferSize(int)}.
 * The test verifies that the buffer size is updated and that the
 * underlying {@link CyclicBuffer} respects the new size.
 *
 * The original test used {@code tracker.add(...)} and
 * {@code tracker.getCopyOfEvents()}, which are not part of the public API
 * of {@link CyclicBufferTracker} in the version used for the kata.
 * To keep the test valid we interact with the internal {@link CyclicBuffer}
 * via reflection.
 */
public class CyclicBufferTracker_setBufferSize_2_SBTest {

    @Test
    public void testSetBufferSize() throws Exception {
        // Create a tracker for generic Object events
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<>();

        // Change the buffer size to a known value
        int newSize = 3;
        tracker.setBufferSize(newSize);

        // Verify that the getter reflects the new size
        assertEquals("Buffer size should be updated by setBufferSize()", newSize, tracker.getBufferSize());

        // -----------------------------------------------------------------
        // Access the private CyclicBuffer field via reflection.
        // This is necessary because the public API does not expose
        // add(...) or getCopyOfEvents(...).
        // -----------------------------------------------------------------
        Field bufferField = CyclicBufferTracker.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        Object buffer = bufferField.get(tracker);
        Class<?> bufferClass = buffer.getClass();

        // Add events directly to the underlying buffer
        Method addMethod = bufferClass.getMethod("add", Object.class);
        for (int i = 0; i < 5; i++) {
            addMethod.invoke(buffer, "event-" + i);
        }

        // Retrieve a copy of the buffered events
        Method asListMethod = bufferClass.getMethod("asList");
        @SuppressWarnings("unchecked")
        List<Object> events = (List<Object>) asListMethod.invoke(buffer);

        // The buffer should contain only the most recent 'newSize' elements
        assertEquals("Buffer should contain exactly the configured number of elements",
                newSize, events.size());

        // Verify that the retained elements are the last ones added
        assertEquals("event-2", events.get(0));
        assertEquals("event-3", events.get(1));
        assertEquals("event-4", events.get(2));
    }
}
