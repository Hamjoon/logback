package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code append(E)} method of {@link AsyncAppenderBase}.
 * The test uses a concrete subclass that exposes a public wrapper around the
 * protected method and provides reflective access to the internal queue.
 */
public class AsyncAppenderBase_append_5_STest {

    /**
     * Minimal concrete subclass that:
     * <ul>
     *   <li>exposes {@code append(E)} via {@code publicAppend}</li>
     *   <li>exposes the internal queue via {@code getQueue()} using reflection</li>
     * </ul>
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        // expose the protected append method
        void publicAppend(Object event) {
            super.append(event);
        }

        /**
         * Returns the internal queue used by {@link AsyncAppenderBase}.
         * The field is private in recent Logback versions, so we obtain it
         * via reflection.
         */
        @SuppressWarnings("unchecked")
        BlockingQueue<Object> getQueue() {
            try {
                Field queueField = AsyncAppenderBase.class.getDeclaredField("queue");
                queueField.setAccessible(true);
                return (BlockingQueue<Object>) queueField.get(this);
            } catch (Exception e) {
                throw new RuntimeException("Unable to access queue field", e);
            }
        }
    }

    @Test
    public void testAppend() {
        // Create the test appender and configure it.
        TestAsyncAppender appender = new TestAsyncAppender();
        appender.setNeverBlock(true);   // we want the non‑blocking behaviour
        appender.setQueueSize(1);       // queue capacity of 1
        appender.start();               // initialise queue and mark appender as started

        BlockingQueue<Object> queue = appender.getQueue();

        // Fill the queue to capacity.
        Object firstEvent = new Object();
        assertTrue("Pre‑condition: queue should accept the first event",
                queue.offer(firstEvent));
        assertEquals("Queue should contain exactly one element before the test append",
                1, queue.size());

        // Attempt to append a second event. Because neverBlock is true and the queue
        // is already full, the event must be discarded and the queue size must stay 1.
        Object secondEvent = new Object();
        appender.publicAppend(secondEvent);

        // Verify that the second event was not added.
        assertEquals("Queue size must remain unchanged when neverBlock is true and the queue is full",
                1, queue.size());

        // Verify that the original event is still present.
        assertSame("The original event must still be the one stored in the queue",
                firstEvent, queue.peek());
    }
}
