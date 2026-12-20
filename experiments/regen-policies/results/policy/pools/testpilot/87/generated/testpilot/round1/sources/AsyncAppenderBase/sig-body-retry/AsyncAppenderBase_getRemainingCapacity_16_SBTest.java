package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

/**
 * Test for {@link AsyncAppenderBase#getRemainingCapacity()}.
 */
public class AsyncAppenderBase_getRemainingCapacity_16_SBTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} that discards
     * the logged event (no real appending is performed).
     */
    private static class StringAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op: we only need the queue behaviour for the test.
        }
    }

    @Test
    public void testGetRemainingCapacity() throws Exception {
        // 1️⃣  Create a concrete appender with a known queue size.
        StringAsyncAppender appender = new StringAsyncAppender();
        appender.setQueueSize(5);                 // capacity = 5

        // Logback components need a Context before they can be started.
        appender.setContext(new ContextBase());

        // 2️⃣  Start the appender – this initialises the internal BlockingQueue.
        appender.start();

        // 3️⃣  Access the private BlockingQueue via reflection.
        Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<String> queue = (BlockingQueue<String>) queueField.get(appender);

        // 4️⃣  Verify remaining capacity when the queue is empty.
        assertEquals("Remaining capacity should be 5 when queue is empty",
                5, appender.getRemainingCapacity());

        // 5️⃣  Fill the queue with two elements and verify the remaining capacity.
        queue.offer("event-1");
        queue.offer("event-2");
        assertEquals("Remaining capacity should be 3 after adding two elements",
                3, appender.getRemainingCapacity());

        // 6️⃣  Fill the queue to its maximum capacity and verify that the remaining capacity is zero.
        queue.offer("event-3");
        queue.offer("event-4");
        queue.offer("event-5");
        assertEquals("Remaining capacity should be 0 when queue is full",
                0, appender.getRemainingCapacity());

        // Clean‑up.
        appender.stop();
    }
}
