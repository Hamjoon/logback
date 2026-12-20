package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AsyncAppenderBase#getNumberOfElementsInQueue()}.
 */
public class AsyncAppenderBase_getNumberOfElementsInQueue_12_SDTest {

    /**
     * Verifies that the number returned by {@code getNumberOfElementsInQueue()}
     * matches the actual size of the internal queue.
     */
    @Test
    public void testGetNumberOfElementsInQueue() throws Exception {
        // Simple DeferredProcessingAware implementation
        class SimpleEvent implements DeferredProcessingAware {
            @Override
            public void prepareForDeferredProcessing() {
                // no‑op
            }
        }

        // Create a concrete AsyncAppenderBase instance for SimpleEvent
        AsyncAppenderBase<SimpleEvent> appender = new AsyncAppenderBase<SimpleEvent>() {
        };
        // Use a small queue size to keep the test fast
        appender.setQueueSize(5);
        appender.start();

        // Initially the queue must be empty
        assertEquals("Queue should be empty after start()", 0, appender.getNumberOfElementsInQueue());

        // Obtain the private queue via reflection and insert two events directly
        Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<SimpleEvent> queue = (BlockingQueue<SimpleEvent>) queueField.get(appender);

        SimpleEvent e1 = new SimpleEvent();
        SimpleEvent e2 = new SimpleEvent();

        queue.offer(e1);
        queue.offer(e2);

        // The public method must now report the exact number of elements
        assertEquals("Queue should contain two elements", 2, appender.getNumberOfElementsInQueue());

        // Clean up
        appender.stop();
    }
}
