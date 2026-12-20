package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ArrayBlockingQueue;

/**
 * Tests the protected {@code append(E)} method of {@link AsyncAppenderBase}
 * via the public {@code doAppend(E)} entry point.
 */
public class AsyncAppenderBase_append_5_STest {

    /**
     * A minimal concrete subclass that lets us inject a bounded queue
     * and avoids starting the background worker thread.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        private final BlockingQueue<String> testQueue;

        TestAsyncAppender(int capacity) {
            this.testQueue = new ArrayBlockingQueue<>(capacity);
        }

        @Override
        protected BlockingQueue<String> createBlockingQueue(int size) {
            // The size argument is ignored – we return the pre‑created queue.
            return testQueue;
        }

        // AsyncAppenderBase.start() is final in some Logback versions,
        // so we cannot annotate it with @Override.
        public void start() {
            // Initialise the queue (super.start() will call createBlockingQueue)
            // but prevent the worker thread from running.
            super.start();
            // Immediately stop the worker to keep the test deterministic.
            super.stop();
        }

        BlockingQueue<String> getQueue() {
            return testQueue;
        }
    }

    @Test
    public void testAppend() {
        // --- scenario 1: queue has space, event should be enqueued ---
        TestAsyncAppender appender = new TestAsyncAppender(1);
        appender.start();                     // initialise the internal queue
        String firstEvent = "first";
        appender.doAppend(firstEvent);        // triggers protected append(E)

        BlockingQueue<String> q = appender.getQueue();
        assertEquals("Queue should contain exactly one element", 1, q.size());
        assertEquals("The enqueued element must be the first event", firstEvent, q.peek());

        // --- scenario 2: queue is full, event should be discarded ---
        // Clear the queue and pre‑fill it to capacity.
        q.clear();
        String prefilled = "pre‑filled";
        assertTrue("Pre‑fill the queue", q.offer(prefilled));

        String secondEvent = "second";
        appender.doAppend(secondEvent);       // attempt to append when full

        // The queue must still contain only the pre‑filled element.
        assertEquals("Queue size must remain 1 after discarding", 1, q.size());
        assertEquals("The element in the queue must be the pre‑filled one",
                prefilled, q.peek());
    }
}
