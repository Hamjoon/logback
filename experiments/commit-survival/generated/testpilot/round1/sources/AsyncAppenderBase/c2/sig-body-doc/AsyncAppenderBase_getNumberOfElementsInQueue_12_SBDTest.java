package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Test for {@link AsyncAppenderBase#getNumberOfElementsInQueue()}.
 */
public class AsyncAppenderBase_getNumberOfElementsInQueue_12_SBDTest {

    /**
     * Minimal concrete subclass of {@link AsyncAppenderBase} so we can instantiate it.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the queue size, not in actual appending.
        }

        /** Allows the test to inject a pre‑populated queue. */
        void setQueue(BlockingQueue<Object> q) {
            this.blockingQueue = q;
        }
    }

    @Test
    public void testGetNumberOfElementsInQueue() {
        // Arrange: create a queue with three elements and inject it into the appender.
        BlockingQueue<Object> queue = new ArrayBlockingQueue<>(10);
        queue.add(new Object());
        queue.add(new Object());
        queue.add(new Object());

        TestAsyncAppender appender = new TestAsyncAppender();
        appender.setQueue(queue);

        // Act: query the number of elements in the queue.
        int size = appender.getNumberOfElementsInQueue();

        // Assert: the size reported by the method matches the actual queue size.
        assertEquals("Queue size should be 3", 3, size);
    }
}
