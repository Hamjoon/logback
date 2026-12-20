package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.BlockingQueue;
import java.lang.reflect.Field;

/**
 * Test for {@link AsyncAppenderBase#getNumberOfElementsInQueue()}.
 */
public class AsyncAppenderBase_getNumberOfElementsInQueue_12_SBTest {

    /**
     * Verifies that {@code getNumberOfElementsInQueue()} returns the exact
     * number of elements currently stored in the internal {@code BlockingQueue}.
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

        // Initialise the internal queue (default size is 256, but we keep it small).
        appender.setQueueSize(4);
        appender.start();

        // Obtain the private BlockingQueue via reflection.
        Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<Object> queue = (BlockingQueue<Object>) queueField.get(appender);

        // Ensure the queue is empty before we start.
        assertEquals(0, appender.getNumberOfElementsInQueue());

        // Add three distinct elements directly to the queue.
        queue.offer(new Object());
        queue.offer(new Object());
        queue.offer(new Object());

        // The public method should now report the exact size.
        assertEquals(3, appender.getNumberOfElementsInQueue());

        // Remove one element and verify the size updates accordingly.
        queue.poll();
        assertEquals(2, appender.getNumberOfElementsInQueue());

        // Clean‑up.
        appender.stop();
    }
}
