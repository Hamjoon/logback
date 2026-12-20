package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

/**
 * Test for {@link AsyncAppenderBase#getNumberOfElementsInQueue()}.
 */
public class AsyncAppenderBase_getNumberOfElementsInQueue_13_SBTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} that works with {@link String} events.
     */
    private static class StringAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op: we only need the queue handling, not actual downstream appending.
        }
    }

    @Test
    public void testGetNumberOfElementsInQueue() throws Exception {
        // Create and start the appender so that its internal queue is initialised.
        StringAsyncAppender appender = new StringAsyncAppender();
        appender.setQueueSize(10);   // ensure enough capacity for the test
        appender.start();

        // Obtain the protected 'blockingQueue' field via reflection.
        Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<String> queue = (BlockingQueue<String>) queueField.get(appender);

        // Populate the queue with three elements.
        queue.put("first");
        queue.put("second");
        queue.put("third");

        // Verify that the size reported by the method matches the actual queue size.
        assertEquals(3, appender.getNumberOfElementsInQueue());

        // Remove one element and check the size again.
        queue.take();
        assertEquals(2, appender.getNumberOfElementsInQueue());

        // Clean up.
        appender.stop();
    }
}
