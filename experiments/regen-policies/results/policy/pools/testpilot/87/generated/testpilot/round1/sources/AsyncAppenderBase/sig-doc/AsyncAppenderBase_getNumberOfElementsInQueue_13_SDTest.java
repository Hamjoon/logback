package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.LinkedBlockingQueue;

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
            @Override
            public void start() {
                // Initialise the queue but deliberately do NOT start the worker thread.
                this.queue = new LinkedBlockingQueue<>(this.queueSize);
                this.isRunning = true;
            }

            @Override
            public void stop() {
                this.isRunning = false;
                if (this.queue != null) {
                    this.queue.clear();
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
