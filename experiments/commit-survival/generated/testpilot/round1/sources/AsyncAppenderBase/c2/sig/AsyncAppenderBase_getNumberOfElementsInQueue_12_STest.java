package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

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

        // AsyncAppenderBase.start() would launch a worker thread that drains the queue.
        // To keep the queue intact we set the protected "started" flag directly via reflection.
        Field startedField = ch.qos.logback.core.AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(asyncAppender, true);   // mark the appender as started without starting the worker

        // Enqueue three distinct events.
        asyncAppender.doAppend(new Object());
        asyncAppender.doAppend(new Object());
        asyncAppender.doAppend(new Object());

        // Verify that the queue reports the correct number of elements.
        assertEquals("Queue should contain three elements", 3, asyncAppender.getNumberOfElementsInQueue());
    }
}
