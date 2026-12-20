package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_setQueueSize_8_SBTest {

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and exercise the {@code setQueueSize} method.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the queueSize handling.
        }
    }

    @Test
    public void testSetQueueSize() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Verify the default queue size (as defined by AsyncAppenderBase)
        int defaultSize = appender.getQueueSize();
        assertTrue("Default queue size should be positive", defaultSize > 0);

        // Change the queue size and verify that the change is reflected.
        int newSize = 1024;
        appender.setQueueSize(newSize);
        assertEquals("Queue size should be updated by setQueueSize()", newSize, appender.getQueueSize());

        // Edge case: setting to a small positive value.
        int smallSize = 1;
        appender.setQueueSize(smallSize);
        assertEquals("Queue size should accept small positive values", smallSize, appender.getQueueSize());

        // Edge case: setting to zero (allowed by the implementation, but may be
        // interpreted later as an unbounded queue). We just ensure the field is set.
        int zeroSize = 0;
        appender.setQueueSize(zeroSize);
        assertEquals("Queue size should be set to zero", zeroSize, appender.getQueueSize());
    }
}
