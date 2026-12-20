package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.BlockingQueue;
import java.lang.reflect.Field;

/**
 * Tests for {@link AsyncAppenderBase#setQueueSize(int)}.
 */
public class AsyncAppenderBase_setQueueSize_8_STest {

    // Simple concrete implementation of the abstract AsyncAppenderBase
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op: we only need the infrastructure for the test
        }
    }

    @Test
    public void testSetQueueSize() throws Exception {
        // Create the appender and set a custom queue size before it is started
        TestAsyncAppender appender = new TestAsyncAppender();
        int initialQueueSize = 10;
        appender.setQueueSize(initialQueueSize);

        // Start the appender – this should create the internal queue with the size we set
        appender.start();

        // Access the private 'queue' field via reflection
        Field queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<String> queue = (BlockingQueue<String>) queueField.get(appender);
        assertNotNull("Queue should be created after start()", queue);

        // The queue is empty, so its remaining capacity must equal the size we configured
        assertEquals("Queue capacity should match the size set before start",
                initialQueueSize, queue.remainingCapacity());

        // Change the queue size after the appender has already been started
        int newQueueSize = 20;
        appender.setQueueSize(newQueueSize);

        // The existing queue must stay unchanged – its capacity should still be the original size
        assertEquals("Queue capacity must remain unchanged after start",
                initialQueueSize, queue.remainingCapacity());

        // Clean up
        appender.stop();
    }
}
