package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class CyclicBufferTracker_setBufferSize_2_SBTest {

    @SuppressWarnings("unchecked")
    private <T> CyclicBuffer<T> invokeGetOrCreateBuffer(CyclicBufferTracker<T> tracker, Object key) throws Exception {
        // The method may be package‑private or protected; use reflection to access it safely.
        Method m = CyclicBufferTracker.class.getDeclaredMethod("getOrCreateBuffer", Object.class);
        m.setAccessible(true);
        return (CyclicBuffer<T>) m.invoke(tracker, key);
    }

    @Test
    public void testSetBufferSize() throws Exception {
        // Create a tracker for String events
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // Set an initial buffer size and verify that newly created buffers use it
        tracker.setBufferSize(5);
        CyclicBuffer<String> firstBuffer = invokeGetOrCreateBuffer(tracker, "first");
        assertEquals("First buffer should have size 5 after initial setBufferSize", 5, firstBuffer.getMaxSize());

        // Change the buffer size and verify that newly created buffers reflect the new size
        tracker.setBufferSize(10);
        CyclicBuffer<String> secondBuffer = invokeGetOrCreateBuffer(tracker, "second");
        assertEquals("Second buffer should have size 10 after second setBufferSize", 10, secondBuffer.getMaxSize());

        // Existing buffers must retain the size they were created with
        assertEquals("First buffer should still have size 5 after bufferSize change", 5, firstBuffer.getMaxSize());
    }
}
