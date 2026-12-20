package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link CyclicBufferTracker#setBufferSize(int)}.
 * The test verifies that the private {@code bufferSize} field is updated
 * when the setter is invoked.  The field is accessed via reflection because
 * {@code CyclicBufferTracker} does not expose a public getter.
 */
public class CyclicBufferTracker_setBufferSize_2_SBTest {

    @Test
    public void testSetBufferSize() throws Exception {
        // Create a tracker instance (type parameter is irrelevant for this test)
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<>();

        // Helper to read the private 'bufferSize' field via reflection
        Field bufferSizeField = CyclicBufferTracker.class.getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);

        // Initial state – the default value is implementation‑specific,
        // but we can still set a known value and verify the change.
        tracker.setBufferSize(3);
        int sizeAfterFirstSet = (int) bufferSizeField.get(tracker);
        assertEquals("bufferSize should be updated to 3", 3, sizeAfterFirstSet);

        // Change the size again and verify the new value
        tracker.setBufferSize(10);
        int sizeAfterSecondSet = (int) bufferSizeField.get(tracker);
        assertEquals("bufferSize should be updated to 10", 10, sizeAfterSecondSet);
    }
}
