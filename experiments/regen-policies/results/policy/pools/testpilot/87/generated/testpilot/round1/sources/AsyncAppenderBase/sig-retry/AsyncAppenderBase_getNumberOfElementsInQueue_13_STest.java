package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.lang.reflect.Field;

/**
 * Tests for {@link AsyncAppenderBase#getNumberOfElementsInQueue()}.
 */
public class AsyncAppenderBase_getNumberOfElementsInQueue_13_STest {

    /**
     * Verifies that {@code getNumberOfElementsInQueue()} returns the exact number of
     * elements currently stored in the internal queue, even when the appender is not
     * fully started (i.e., the worker thread is not running). The test manually
     * injects a queue via reflection, marks the appender as started, and then
     * enqueues events both directly and through {@code doAppend(...)}.
     */
    @Test
    public void testGetNumberOfElementsInQueue() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a concrete AsyncAppenderBase instance (subclass provides
        //    a no‑op implementation of the abstract subAppend method).
        // --------------------------------------------------------------------
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            // No‑op – we only care about the queue size.
            protected void subAppend(Object eventObject) {
                // intentionally left blank
            }
        };

        // --------------------------------------------------------------------
        // 2. Mark the appender as started without invoking the real start()
        //    method (which would spawn a worker thread that would consume the
        //    queue). The 'started' flag lives in the superclass AppenderBase.
        // --------------------------------------------------------------------
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(appender, true);

        // --------------------------------------------------------------------
        // 3. Create a fresh queue, pre‑populate it with two dummy objects and
        //    inject it into the appender via reflection.
        // --------------------------------------------------------------------
        BlockingQueue<Object> queue = new LinkedBlockingQueue<>();
        queue.add(new Object());
        queue.add(new Object());

        Field queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(appender, queue);

        // --------------------------------------------------------------------
        // 4. Verify that the reported size matches the pre‑populated elements.
        // --------------------------------------------------------------------
        assertEquals("Queue should contain the two manually added elements",
                2, appender.getNumberOfElementsInQueue());

        // --------------------------------------------------------------------
        // 5. Enqueue an additional event using the public API (doAppend) and
        //    confirm that the size increments accordingly.
        // --------------------------------------------------------------------
        appender.doAppend(new Object());

        assertEquals("Queue should contain three elements after doAppend",
                3, appender.getNumberOfElementsInQueue());
    }
}
