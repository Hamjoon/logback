package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

/**
 * Tests for {@link AsyncAppenderBase#getNumberOfElementsInQueue()}.
 */
public class AsyncAppenderBase_getNumberOfElementsInQueue_13_SBTest {

    /**
     * Verifies that {@code getNumberOfElementsInQueue()} returns the exact number of
     * elements currently stored in the internal {@code BlockingQueue}. The test
     * creates a concrete subclass of {@code AsyncAppenderBase}, starts it (which
     * creates the queue), injects a few dummy objects via reflection, and checks the
     * reported size. It also checks that an empty queue reports zero.
     */
    @Test
    public void testGetNumberOfElementsInQueue() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a minimal concrete implementation of AsyncAppenderBase.
        // --------------------------------------------------------------------
        class TestAsyncAppender extends AsyncAppenderBase<Object> {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we only need the queue handling, not actual appending.
            }
        }

        TestAsyncAppender appender = new TestAsyncAppender();

        // AsyncAppenderBase (like all components in Logback) needs a Context
        // before it can be started. Without a Context the internal queue is never
        // initialised, which caused the original NPE.
        appender.setContext(new ContextBase());

        // Use a small queue size to keep the test lightweight.
        appender.setQueueSize(10);
        appender.start(); // initialises the internal blockingQueue

        // --------------------------------------------------------------------
        // 2. Obtain the private BlockingQueue field via reflection.
        // --------------------------------------------------------------------
        Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<Object> queue = (BlockingQueue<Object>) queueField.get(appender);

        // Ensure the queue is initially empty.
        assertEquals("Queue should start empty", 0, appender.getNumberOfElementsInQueue());

        // --------------------------------------------------------------------
        // 3. Add a known number of dummy elements.
        // --------------------------------------------------------------------
        int elementsToAdd = 3;
        for (int i = 0; i < elementsToAdd; i++) {
            queue.add(new Object());
        }

        // Verify that the accessor reports the correct size.
        assertEquals("Queue size should match number of inserted elements",
                elementsToAdd, appender.getNumberOfElementsInQueue());

        // --------------------------------------------------------------------
        // 4. Clear the queue and verify size returns to zero.
        // --------------------------------------------------------------------
        queue.clear();
        assertEquals("Queue size should be zero after clear()", 0, appender.getNumberOfElementsInQueue());

        // Clean up.
        appender.stop();
    }
}
