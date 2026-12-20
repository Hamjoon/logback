package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

/**
 * Tests for {@link AsyncAppenderBase#getRemainingCapacity()}.
 */
public class AsyncAppenderBase_getRemainingCapacity_15_STest {

    /**
     * Minimal concrete implementation of the abstract {@link AsyncAppenderBase}.
     */
    private static class StringAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op: we are only interested in the queue behaviour.
        }
    }

    @Test
    public void testGetRemainingCapacity() throws Exception {
        // Create the appender with a small, known queue size.
        StringAsyncAppender appender = new StringAsyncAppender();
        appender.setQueueSize(3);
        // Prevent the appender from blocking when the queue is full.
        appender.setNeverBlock(true);
        appender.start();

        // --------------------------------------------------------------------
        // Access the internal queue via reflection.
        // In older Logback versions the field is called "queue", in newer
        // versions it has been renamed to "eventQueue".  We try both names
        // to keep the test compatible with all supported releases.
        // --------------------------------------------------------------------
        Field queueField;
        try {
            queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        } catch (NoSuchFieldException e) {
            // Fallback for newer Logback versions.
            queueField = AsyncAppenderBase.class.getDeclaredField("eventQueue");
        }
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<String> queue = (BlockingQueue<String>) queueField.get(appender);

        // Initially the queue is empty, so remaining capacity equals the size.
        assertEquals(3, appender.getRemainingCapacity());

        // Add one element and verify the remaining capacity decreases.
        assertTrue(queue.offer("msg1"));
        assertEquals(2, appender.getRemainingCapacity());

        // Fill the queue completely.
        assertTrue(queue.offer("msg2"));
        assertTrue(queue.offer("msg3"));
        assertEquals(0, appender.getRemainingCapacity());

        // Clean up.
        appender.stop();
    }
}
