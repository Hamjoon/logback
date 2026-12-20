package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Tests for {@link AsyncAppenderBase#getNumberOfElementsInQueue()}.
 */
public class AsyncAppenderBase_getNumberOfElementsInQueue_12_STest {

    @Test
    public void testGetNumberOfElementsInQueue() throws Exception {
        // Create a concrete AsyncAppenderBase instance (the generic type can be Object for the test)
        AsyncAppenderBase<Object> asyncAppender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we only care about the queue, not about actual processing.
            }
        };

        // Configure a small queue size that is large enough for the test.
        asyncAppender.setQueueSize(10);

        // -----------------------------------------------------------------
        // Manually initialise the internal state that would normally be set
        // by AsyncAppenderBase.start().
        // -----------------------------------------------------------------

        // 1) Mark the appender as started (the field is declared in AppenderBase)
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        // Use the primitive‑specific setter to avoid any autoboxing issues.
        startedField.setBoolean(asyncAppender, true);

        // 2) Initialise the queue that AsyncAppenderBase uses internally.
        // The field name in AsyncAppenderBase is "queue".
        Field queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(asyncAppender, new LinkedBlockingQueue<Object>(asyncAppender.getQueueSize()));

        // -----------------------------------------------------------------
        // Enqueue three distinct events.
        // -----------------------------------------------------------------
        asyncAppender.doAppend(new Object());
        asyncAppender.doAppend(new Object());
        asyncAppender.doAppend(new Object());

        // Verify that the queue reports the correct number of elements.
        assertEquals("Queue should contain three elements", 3,
                asyncAppender.getNumberOfElementsInQueue());
    }
}
