package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.BlockingQueue;

/**
 * Tests for {@link AsyncAppenderBase#isQueueBelowDiscardingThreshold()}.
 */
public class AsyncAppenderBase_isQueueBelowDiscardingThreshold_6_SBTest {

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase} that
     * exposes the protected {@code blockingQueue} for test manipulation.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        TestAsyncAppender() {
            // required by the base class
            this.addAppenderAttachableImpl(new AppenderAttachableImpl<>());
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the queue behaviour.
        }

        /** Expose the queue so the test can fill it directly. */
        BlockingQueue<Object> getQueue() {
            return this.blockingQueue;
        }
    }

    @Test
    public void testIsQueueBelowDiscardingThreshold() {
        // configure a small queue so we can control its remaining capacity
        TestAsyncAppender appender = new TestAsyncAppender();
        appender.setQueueSize(5);          // capacity = 5
        appender.setDiscardingThreshold(2); // threshold = 2
        appender.start();                  // creates the BlockingQueue

        // ---- scenario 1: remaining capacity < discardingThreshold ----
        // Fill the queue with 4 elements → remainingCapacity = 1 (< 2)
        BlockingQueue<Object> q = appender.getQueue();
        for (int i = 0; i < 4; i++) {
            assertTrue("queue should accept element " + i, q.offer(new Object()));
        }
        assertTrue("isQueueBelowDiscardingThreshold should be true when remaining capacity (1) < threshold (2)",
                appender.isQueueBelowDiscardingThreshold());

        // ---- scenario 2: remaining capacity >= discardingThreshold ----
        // Remove one element → size = 3, remainingCapacity = 2 (== threshold)
        q.poll();
        assertFalse("isQueueBelowDiscardingThreshold should be false when remaining capacity (2) >= threshold (2)",
                appender.isQueueBelowDiscardingThreshold());

        // Clean up
        appender.stop();
    }
}
