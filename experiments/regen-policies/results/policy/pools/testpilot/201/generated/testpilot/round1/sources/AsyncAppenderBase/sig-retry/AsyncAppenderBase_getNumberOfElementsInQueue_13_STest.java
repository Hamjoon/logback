package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

/**
 * Fixed test for {@link AsyncAppenderBase#getNumberOfElementsInQueue()}.
 * The original test tried to call a non‑existent {@code addToQueue} method.
 * This version enqueues elements via reflection, accessing the internal
 * {@code queue} field directly, which works regardless of the exact
 * Logback version.
 */
public class AsyncAppenderBase_getNumberOfElementsInQueue_13_STest {

    /** Concrete subclass exposing a way to enqueue events for testing. */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op: we are only interested in the queue behaviour.
        }

        /** Helper to add an element to the internal queue using reflection. */
        public void enqueue(String event) {
            try {
                Field queueField = AsyncAppenderBase.class.getDeclaredField("queue");
                queueField.setAccessible(true);
                @SuppressWarnings("unchecked")
                BlockingQueue<String> queue = (BlockingQueue<String>) queueField.get(this);
                // Use offer to respect the queue's capacity semantics.
                if (!queue.offer(event)) {
                    throw new IllegalStateException("Failed to enqueue element: queue may be full");
                }
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException("Unable to access internal queue", e);
            }
        }
    }

    @Test
    public void testGetNumberOfElementsInQueue() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Initialise the appender (creates the internal queue)
        appender.start();

        // Initially the queue should be empty
        assertEquals("Queue should be empty after start()", 0, appender.getNumberOfElementsInQueue());

        // Add a few elements
        appender.enqueue("first");
        appender.enqueue("second");
        appender.enqueue("third");

        // Verify the reported size matches the number of enqueued elements
        assertEquals("Queue size should reflect enqueued elements", 3, appender.getNumberOfElementsInQueue());

        // Clean up
        appender.stop();
    }
}
