package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.BlockingQueue;

/**
 * Tests for {@link AsyncAppenderBase#isQueueBelowDiscardingThreshold()}.
 */
public class AsyncAppenderBase_isQueueBelowDiscardingThreshold_6_SBTest {

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it in the test.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }
    }

    @Test
    public void testIsQueueBelowDiscardingThreshold() {
        // Create the appender with a small queue so we can control its state.
        TestAsyncAppender appender = new TestAsyncAppender();

        // AsyncAppenderBase (like all Logback components) needs a Context and a name
        // before it can be started. Without these, start() does not initialise the
        // internal BlockingQueue, leading to a NPE when we try to use it.
        appender.setContext(new ContextBase());
        appender.setName("test");

        appender.setQueueSize(2);          // capacity = 2
        appender.setDiscardingThreshold(1); // discarding threshold = 1
        appender.start();                  // creates the internal BlockingQueue

        // The queue is protected; we are in the same package, so we can access it directly.
        @SuppressWarnings("unchecked")
        BlockingQueue<Object> queue = (BlockingQueue<Object>) appender.blockingQueue;

        // Fill the queue completely → remainingCapacity == 0  (< discardingThreshold)
        assertTrue(queue.offer(new Object()));
        assertTrue(queue.offer(new Object()));
        assertEquals(0, queue.remainingCapacity());

        // The method should report that the queue is below the discarding threshold.
        assertTrue("Queue should be below discarding threshold when remainingCapacity < threshold",
                appender.isQueueBelowDiscardingThreshold());

        // Remove one element → remainingCapacity == 1 (== discardingThreshold)
        assertNotNull(queue.poll());
        assertEquals(1, queue.remainingCapacity());

        // Now the queue is NOT below the discarding threshold.
        assertFalse("Queue should NOT be below discarding threshold when remainingCapacity >= threshold",
                appender.isQueueBelowDiscardingThreshold());

        appender.stop();
    }
}
