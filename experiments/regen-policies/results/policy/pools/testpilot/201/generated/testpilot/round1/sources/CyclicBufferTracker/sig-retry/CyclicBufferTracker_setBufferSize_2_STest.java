package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link CyclicBufferTracker#setBufferSize(int)}.
 */
public class CyclicBufferTracker_setBufferSize_2_STest {

    @Test
    public void testSetBufferSize() throws Exception {
        // Create a tracker and set an initial buffer size
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(2);

        // Obtain the buffer for the current thread and verify its internal maxSize is 2
        CyclicBuffer<String> bufferInMainThread = getThreadLocalBuffer(tracker);
        int maxSizeMain = getMaxSize(bufferInMainThread);
        assertEquals("Initial buffer size should be 2", 2, maxSizeMain);

        // Change the buffer size to a larger value
        tracker.setBufferSize(5);

        // In the same thread the existing buffer should keep the old size
        int maxSizeAfterChangeSameThread = getMaxSize(bufferInMainThread);
        assertEquals("Existing buffer should retain its original size after setBufferSize", 2,
                maxSizeAfterChangeSameThread);

        // In a new thread a fresh buffer should be created with the new size (5)
        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicInteger sizeInNewThread = new AtomicInteger(-1);

        Thread t = new Thread(() -> {
            try {
                CyclicBuffer<String> bufferInNewThread = getThreadLocalBuffer(tracker);
                sizeInNewThread.set(getMaxSize(bufferInNewThread));
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                latch.countDown();
            }
        });
        t.start();
        latch.await();

        assertEquals("Buffer created in a new thread should reflect the updated size", 5,
                sizeInNewThread.get());
    }

    /**
     * Uses reflection to invoke the private {@code getThreadLocalBuffer()} method of
     * {@link CyclicBufferTracker}.
     */
    @SuppressWarnings("unchecked")
    private static <T> CyclicBuffer<T> getThreadLocalBuffer(CyclicBufferTracker<T> tracker)
            throws Exception {
        Method method = CyclicBufferTracker.class.getDeclaredMethod("getThreadLocalBuffer");
        method.setAccessible(true);
        return (CyclicBuffer<T>) method.invoke(tracker);
    }

    /**
     * Uses reflection to read the private {@code maxSize} field of {@link CyclicBuffer}.
     */
    private static int getMaxSize(CyclicBuffer<?> buffer) throws Exception {
        Field maxSizeField = CyclicBuffer.class.getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);
        return (int) maxSizeField.get(buffer);
    }
}
