package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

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
    public void testSetQueueSize() throws Exception {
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

        // The queue should be an ArrayBlockingQueue with the requested capacity.
        assertTrue("Queue should be an ArrayBlockingQueue", queue instanceof ArrayBlockingQueue);
        Field capacityField = ArrayBlockingQueue.class.getDeclaredField("capacity");
        capacityField.setAccessible(true);
        int capacity = (int) capacityField.get(queue);
        assertEquals("Queue capacity should match the value set via setQueueSize", 5, capacity);

        // -------------------------------------------------
        // 2. Verify that an illegal (non‑positive) size prevents start.
        // -------------------------------------------------
        TestAsyncAppender badAppender = new TestAsyncAppender();
        badAppender.setQueueSize(0);       // illegal size
        badAppender.start();               // start should fail internally

        // The appender must not be marked as started.
        assertFalse("Appender should not be started when queueSize <= 0", badAppender.isStarted());
    }
}
