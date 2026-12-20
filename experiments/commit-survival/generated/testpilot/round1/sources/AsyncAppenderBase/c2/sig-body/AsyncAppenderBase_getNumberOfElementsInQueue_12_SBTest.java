package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import java.util.concurrent.LinkedBlockingQueue;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getNumberOfElementsInQueue_12_SBTest {

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase} required for testing.
     * The {@code appendLoopOnAppenders} method is a no‑op because we are only interested
     * in the internal queue size, not in actual event processing.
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
