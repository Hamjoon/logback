package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.BlockingQueue;
import java.lang.reflect.Field;

/**
 * Tests for {@link AsyncAppenderBase#isQueueBelowDiscardingThreshold()}.
 */
public class AsyncAppenderBase_isQueueBelowDiscardingThreshold_6_STest {

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase} for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        // No‑op: we are only interested in the queue behaviour.
        @Override
        protected void append(String eventObject) {
            // no operation
        }

        @Override
        public void start() {
            // Ensure the queue is created before the super.start() logic runs.
            // The super.start() will create the queue based on the configured size.
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    /**
     * Helper that returns the internal queue of an {@link AsyncAppenderBase}
     * instance using reflection. The field name changed between Logback versions
     * (it used to be {@code queue} and later became {@code eventQueue}), so we
     * try both names.
     */
    @SuppressWarnings("unchecked")
    private static <E> BlockingQueue<E> getInternalQueue(AsyncAppenderBase<E> appender) throws Exception {
        Class<?> clazz = AsyncAppenderBase.class;
        Field queueField;
        try {
            queueField = clazz.getDeclaredField("queue");
        } catch (NoSuchFieldException e) {
            // Fallback for newer Logback versions where the field is called "eventQueue".
            queueField = clazz.getDeclaredField("eventQueue");
        }
        queueField.setAccessible(true);
        return (BlockingQueue<E>) queueField.get(appender);
    }

    @Test
    public void testIsQueueBelowDiscardingThreshold() throws Exception {
        // Create the appender and configure it.
        TestAsyncAppender appender = new TestAsyncAppender();
        appender.setQueueSize(10);          // capacity of the internal queue
        appender.setDiscardingThreshold(5); // threshold we want to test
        appender.start();

        // Obtain the private queue field via reflection (compatible with multiple Logback versions).
        BlockingQueue<String> queue = getInternalQueue(appender);

        // 1. Empty queue → size 0 < threshold 5 → should be true.
        assertTrue("Queue empty should be below discarding threshold",
                appender.isQueueBelowDiscardingThreshold());

        // 2. Fill the queue up to the threshold (size == 5) → should be false.
        for (int i = 0; i < 5; i++) {
            queue.offer("msg-" + i);
        }
        assertFalse("Queue size equal to threshold should NOT be below discarding threshold",
                appender.isQueueBelowDiscardingThreshold());

        // 3. Remove one element (size becomes 4) → should be true again.
        queue.poll();
        assertTrue("Queue size below threshold should be below discarding threshold",
                appender.isQueueBelowDiscardingThreshold());

        // 4. When discardingThreshold is set to 0, the method must always return true.
        appender.setDiscardingThreshold(0);
        assertTrue("When discardingThreshold is 0 the method must always return true",
                appender.isQueueBelowDiscardingThreshold());

        // Clean up.
        appender.stop();
    }
}
