package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.lang.reflect.Field;

/**
 * Test for {@link AsyncAppenderBase#getNumberOfElementsInQueue()}.
 */
public class AsyncAppenderBase_getNumberOfElementsInQueue_12_SBTest {

    /**
     * Verifies that {@code getNumberOfElementsInQueue()} returns the exact
     * number of elements currently stored in the internal {@code BlockingQueue}.
     *
     * <p>This test bypasses the internal start‑up logic of {@link AsyncAppenderBase}
     * (which creates a worker thread that would immediately drain the queue) by
     * injecting a {@link LinkedBlockingQueue} instance via reflection. This
     * guarantees that the queue contents remain under the test's control.</p>
     */
    @Test
    public void testGetNumberOfElementsInQueue() throws Exception {
        // Create a concrete instance of the abstract AsyncAppenderBase.
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we only need the queue handling logic.
            }
        };

        // Initialise a small queue (capacity 4) and inject it via reflection.
        BlockingQueue<Object> injectedQueue = new LinkedBlockingQueue<>(4);
        Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        queueField.setAccessible(true);
        queueField.set(appender, injectedQueue);

        // The queue should be empty initially.
        assertEquals("Queue should be empty after injection", 0,
                appender.getNumberOfElementsInQueue());

        // Add three distinct elements directly to the injected queue.
        injectedQueue.offer(new Object());
        injectedQueue.offer(new Object());
        injectedQueue.offer(new Object());

        // The public method should now report the exact size.
        assertEquals("Queue should contain three elements", 3,
                appender.getNumberOfElementsInQueue());

        // Remove one element and verify the size updates accordingly.
        injectedQueue.poll();
        assertEquals("Queue should contain two elements after one poll", 2,
                appender.getNumberOfElementsInQueue());
    }
}
