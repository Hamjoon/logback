package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.LinkedBlockingQueue;
import java.lang.reflect.Field;

/**
 * Tests for {@link AsyncAppenderBase#getNumberOfElementsInQueue()}.
 */
public class AsyncAppenderBase_getNumberOfElementsInQueue_13_SDTest {

    /**
     * Verifies that the number of elements reported by {@code getNumberOfElementsInQueue()}
     * matches the number of events that have been enqueued and that the count returns to
     * zero after the appender is stopped.
     */
    @Test
    public void testGetNumberOfElementsInQueue() {
        // Create a concrete AsyncAppenderBase that does not start a worker thread.
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {

            /** Helper to set a private field via reflection. */
            private void setPrivateField(String name, Object value) {
                try {
                    Field f = AsyncAppenderBase.class.getDeclaredField(name);
                    f.setAccessible(true);
                    f.set(this, value);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }

            /** Helper to get a private field via reflection. */
            private Object getPrivateField(String name) {
                try {
                    Field f = AsyncAppenderBase.class.getDeclaredField(name);
                    f.setAccessible(true);
                    return f.get(this);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }

            @Override
            public void start() {
                // Initialise the queue but deliberately do NOT start the worker thread.
                int size = (int) getPrivateField("queueSize");
                setPrivateField("queue", new LinkedBlockingQueue<>(size));
                setPrivateField("isRunning", true);
            }

            @Override
            public void stop() {
                // Mark the appender as stopped and clear the queue.
                setPrivateField("isRunning", false);
                @SuppressWarnings("unchecked")
                LinkedBlockingQueue<Object> q = (LinkedBlockingQueue<Object>) getPrivateField("queue");
                if (q != null) {
                    q.clear();
                }
            }

            @Override
            protected void append(Object eventObject) {
                // No‑op – we only care about the queuing behaviour.
            }
        };

        // Use a small queue size for the test.
        appender.setQueueSize(5);
        appender.start();

        // Enqueue three distinct events.
        appender.doAppend("event-1");
        appender.doAppend("event-2");
        appender.doAppend("event-3");

        // The queue should now contain exactly three elements.
        assertEquals("Queue should contain three elements after three appends",
                3, appender.getNumberOfElementsInQueue());

        // Stop the appender – this clears the queue.
        appender.stop();

        // After stopping, the queue must be empty.
        assertEquals("Queue should be empty after the appender is stopped",
                0, appender.getNumberOfElementsInQueue());
    }
}
