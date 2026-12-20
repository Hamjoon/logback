package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;

public class AsyncAppenderBase_getRemainingCapacity_15_SDTest {

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and exercise {@link AsyncAppenderBase#getRemainingCapacity()}.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the queue behaviour.
        }

        @Override
        public void start() {
            // Initialise the queue with the configured size without starting the worker thread.
            // The super implementation creates the queue based on the current queueSize.
            super.start();
        }
    }

    @Test
    public void testGetRemainingCapacity() throws Exception {
        // Create the appender and configure a small queue size for easy verification.
        TestAsyncAppender appender = new TestAsyncAppender();
        appender.setQueueSize(3);
        appender.start(); // initialise the internal queue

        // Obtain the private BlockingQueue field via reflection.
        // The field name has changed in different Logback versions (e.g. "queue" or "eventQueue").
        Field queueField;
        try {
            queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        } catch (NoSuchFieldException e) {
            // fallback for newer Logback versions
            queueField = AsyncAppenderBase.class.getDeclaredField("eventQueue");
        }
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<Object> queue = (BlockingQueue<Object>) queueField.get(appender);

        // 1. Initially the queue is empty – remaining capacity should equal the queue size.
        assertEquals("Initial remaining capacity should be 3", 3, appender.getRemainingCapacity());

        // 2. Add a single element and verify the capacity decreases by one.
        assertTrue("Offer should succeed", queue.offer(new Object()));
        assertEquals("Remaining capacity after one element", 2, appender.getRemainingCapacity());

        // 3. Fill the queue to its maximum capacity.
        assertTrue(queue.offer(new Object()));
        assertTrue(queue.offer(new Object()));
        assertEquals("Remaining capacity when full", 0, appender.getRemainingCapacity());

        // 4. Remove one element and ensure the capacity increases accordingly.
        assertNotNull("Poll should return an element", queue.poll());
        assertEquals("Remaining capacity after removing one element", 1, appender.getRemainingCapacity());

        // Clean up.
        appender.stop();
    }
}
