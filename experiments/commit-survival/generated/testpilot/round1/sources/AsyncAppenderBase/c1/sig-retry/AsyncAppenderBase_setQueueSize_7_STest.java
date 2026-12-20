package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.BlockingQueue;

/**
 * Tests for {@link AsyncAppenderBase#setQueueSize(int)}.
 */
public class AsyncAppenderBase_setQueueSize_7_STest {

    /**
     * Concrete implementation of {@link AsyncAppenderBase} that captures the
     * error message passed to {@code addError}. This allows us to verify that
     * an error is reported for illegal queue sizes without using Mockito,
     * which cannot intercept self‑invocations.
     */
    private static class TestAppender extends AsyncAppenderBase<String> {
        String capturedErrorMessage;

        @Override
        public void addError(String msg) {
            super.addError(msg);
            this.capturedErrorMessage = msg;
        }
    }

    @Test
    public void testSetQueueSize() throws Exception {
        // 1. Illegal queue size (<=0) should trigger an error and leave the internal size unchanged
        TestAppender appender = new TestAppender();
        appender.setQueueSize(0);
        assertNotNull("addError should have been called for an invalid queue size", appender.capturedErrorMessage);
        assertTrue("Error message should mention an invalid queueSize",
                appender.capturedErrorMessage.matches("Invalid queueSize.*"));

        // 2. Set a legal queue size and start the appender
        final int expectedSize = 5;
        appender.setQueueSize(expectedSize);
        appender.start();

        // 3. Use reflection to obtain the private queue created during start()
        java.lang.reflect.Field queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<String> queue = (BlockingQueue<String>) queueField.get(appender);
        assertNotNull("Queue should have been created after start()", queue);

        // 4. Verify that the queue respects the size we set:
        //    - we can insert exactly `expectedSize` elements,
        //    - the next insertion must fail (queue is full).
        for (int i = 0; i < expectedSize; i++) {
            assertTrue("Queue should accept element " + i, queue.offer("msg-" + i));
        }
        assertFalse("Queue should be full after " + expectedSize + " elements", queue.offer("overflow"));

        // Clean up
        appender.stop();
    }
}
