package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Tests for {@link AsyncAppenderBase#setQueueSize(int)}.
 */
public class AsyncAppenderBase_setQueueSize_8_STest {

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase} for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op – we only need the queue handling logic.
        }
    }

    @Test
    public void testSetQueueSizePositive() throws Exception {
        // -------------------------------------------------
        // 1. Verify that a positive queue size is honoured.
        // -------------------------------------------------
        TestAsyncAppender appender = new TestAsyncAppender();
        appender.setQueueSize(5);          // set a custom size
        appender.start();                  // initialise the internal queue

        // Access the private BlockingQueue field via reflection.
        Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        queueField.setAccessible(true);
        BlockingQueue<?> queue = (BlockingQueue<?>) queueField.get(appender);

        // The queue should be a bounded implementation (ArrayBlockingQueue or LinkedBlockingQueue).
        assertTrue("Queue should be a bounded BlockingQueue",
                queue instanceof ArrayBlockingQueue || queue instanceof LinkedBlockingQueue);

        // Both implementations expose a private int field named "capacity".
        Field capacityField = queue.getClass().getDeclaredField("capacity");
        capacityField.setAccessible(true);
        int capacity = (int) capacityField.get(queue);

        assertEquals("Queue capacity should match the value set via setQueueSize", 5, capacity);
    }

    @Test
    public void testSetQueueSizeIllegal() {
        // -------------------------------------------------
        // 2. Verify that an illegal (negative) size prevents start.
        // -------------------------------------------------
        TestAsyncAppender badAppender = new TestAsyncAppender();
        badAppender.setQueueSize(-1);      // illegal size
        badAppender.start();               // start should fail internally

        // The appender must not be marked as started.
        assertFalse("Appender should not be started when queueSize < 0", badAppender.isStarted());
    }
}
