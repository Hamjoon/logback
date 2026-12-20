package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.assertEquals;

/**
 * Test that {@link AsyncAppenderBase#getNumberOfElementsInQueue()} correctly reports the
 * size of the internal queue.
 *
 * <p>The concrete subclass provides a no‑op implementation of the abstract
 * {@code appendLoopOnAppenders} method – we are only interested in the queue
 * handling logic, not in actual event processing.</p>
 */
public class AsyncAppenderBase_getNumberOfElementsInQueue_12_SBTest {

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase} required for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void appendLoopOnAppenders(Object eventObject) {
            // No‑op – we do not want a worker thread to consume the queue.
        }
    }

    @Test
    public void testGetNumberOfElementsInQueue() throws Exception {
        // Create the concrete appender instance.
        TestAsyncAppender appender = new TestAsyncAppender();

        // Replace the internal blocking queue with a controllable LinkedBlockingQueue.
        Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        LinkedBlockingQueue<Object> testQueue = new LinkedBlockingQueue<>();
        queueField.set(appender, testQueue);

        // Populate the queue with a known number of elements.
        int expectedSize = 5;
        for (int i = 0; i < expectedSize; i++) {
            testQueue.add(new Object());
        }

        // Verify that the public method reports the correct size.
        int actualSize = appender.getNumberOfElementsInQueue();
        assertEquals("Queue size reported by getNumberOfElementsInQueue() should match the number of inserted elements",
                     expectedSize, actualSize);
    }
}
