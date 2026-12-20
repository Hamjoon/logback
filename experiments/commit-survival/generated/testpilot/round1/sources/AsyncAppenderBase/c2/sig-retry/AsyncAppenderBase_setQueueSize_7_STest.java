package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

/**
 * Tests for {@link AsyncAppenderBase#setQueueSize(int)}.
 */
public class AsyncAppenderBase_setQueueSize_7_STest {

    @Test
    public void testSetQueueSize() throws Exception {
        // Create a minimal concrete AsyncAppenderBase instance.
        AsyncAppenderBase<String> appender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op: we only care about the queue handling.
            }
        };

        // Set a custom queue size *before* the appender is started.
        appender.setQueueSize(5);
        appender.start();

        // Access the private queue field via reflection.
        // In older Logback versions the field is called "queue",
        // in newer versions it has been renamed to "eventQueue".
        Field queueField;
        try {
            queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        } catch (NoSuchFieldException e) {
            // fallback for newer Logback releases
            queueField = AsyncAppenderBase.class.getDeclaredField("eventQueue");
        }
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<String> queue = (BlockingQueue<String>) queueField.get(appender);
        assertNotNull("Queue should have been created after start()", queue);

        // The capacity of a LinkedBlockingQueue is the sum of its current size
        // and the remaining capacity.
        int capacity = queue.size() + queue.remainingCapacity();
        assertEquals("Queue capacity should match the size set before start()", 5, capacity);

        // Changing the queue size after the appender has started must NOT
        // re‑create the queue, therefore the capacity should stay unchanged.
        appender.setQueueSize(10);
        int capacityAfterChange = queue.size() + queue.remainingCapacity();
        assertEquals("Queue capacity must remain unchanged after setQueueSize() post‑start", 5, capacityAfterChange);

        // Clean up.
        appender.stop();
    }
}
