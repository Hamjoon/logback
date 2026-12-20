package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ArrayBlockingQueue;

/**
 * Tests the protected {@code append(E)} method of {@link AsyncAppenderBase}.
 * The test uses a concrete subclass that exposes a public wrapper around the
 * protected method and overrides {@code start()} so that the internal worker
 * thread is not started (avoiding interference with the test).
 */
public class AsyncAppenderBase_append_5_STest {

    /**
     * A minimal concrete subclass that:
     * <ul>
     *   <li>exposes {@code append(E)} via {@code publicAppend}</li>
     *   <li>overrides {@code start()} to initialise a tiny queue and mark the
     *       appender as started without launching the background worker thread.</li>
     * </ul>
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        // expose the protected append method
        void publicAppend(Object event) {
            super.append(event);
        }

        @Override
        public void start() {
            // initialise a queue with capacity 1 and mark the appender as started.
            // The queue field is protected in AsyncAppenderBase, so we can set it directly.
            this.queue = new ArrayBlockingQueue<>(1);
            this.started = true; // 'started' is protected in AppenderBase
        }
    }

    @Test
    public void testAppend() {
        // Create the test appender and configure it.
        TestAsyncAppender appender = new TestAsyncAppender();
        appender.setNeverBlock(true);   // we want the non‑blocking behaviour
        appender.setQueueSize(1);       // queue capacity of 1 (already enforced by our start())
        appender.start();               // initialise queue and set started flag

        // Fill the queue to capacity.
        Object firstEvent = new Object();
        assertTrue("Pre‑condition: queue should accept the first event",
                appender.queue.offer(firstEvent));
        assertEquals("Queue should contain exactly one element before the test append",
                1, appender.queue.size());

        // Attempt to append a second event. Because neverBlock is true and the queue
        // is already full, the event must be discarded and the queue size must stay 1.
        Object secondEvent = new Object();
        appender.publicAppend(secondEvent);

        // Verify that the second event was not added.
        assertEquals("Queue size must remain unchanged when neverBlock is true and the queue is full",
                1, appender.queue.size());

        // Verify that the original event is still present.
        assertSame("The original event must still be the one stored in the queue",
                firstEvent, appender.queue.peek());
    }
}
