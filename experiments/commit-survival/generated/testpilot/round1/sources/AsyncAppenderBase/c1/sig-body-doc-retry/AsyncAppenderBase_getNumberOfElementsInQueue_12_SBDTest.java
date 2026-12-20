package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.assertEquals;

public class AsyncAppenderBase_getNumberOfElementsInQueue_12_SBDTest {

    @Test
    public void testGetNumberOfElementsInQueue() throws Exception {
        // Create a minimal concrete AsyncAppenderBase instance
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we only need the queue handling logic
            }
        };

        // AsyncAppenderBase needs a Context before it can be started.
        appender.setContext(new ContextBase());

        // Configure a small queue and start the appender (initialises the queue)
        appender.setQueueSize(5);
        appender.start();

        // Obtain the private BlockingQueue via reflection
        Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<Object> queue = (BlockingQueue<Object>) queueField.get(appender);

        // Initially the queue should be empty
        assertEquals(0, appender.getNumberOfElementsInQueue());

        // Add three elements directly to the queue
        queue.add(new Object());
        queue.add(new Object());
        queue.add(new Object());

        // The reported size must match the actual queue size
        assertEquals(3, appender.getNumberOfElementsInQueue());

        // Remove one element and verify the size updates accordingly
        queue.poll();
        assertEquals(2, appender.getNumberOfElementsInQueue());

        // Clean up
        appender.stop();
    }
}
