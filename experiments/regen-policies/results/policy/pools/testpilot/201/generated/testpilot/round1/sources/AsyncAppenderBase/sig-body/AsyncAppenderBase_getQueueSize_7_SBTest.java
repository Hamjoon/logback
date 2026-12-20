package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AsyncAppenderBase#getQueueSize()}.
 */
public class AsyncAppenderBase_getQueueSize_7_SBTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and exercise {@code getQueueSize()}.
     */
    private static class MinimalAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the queue size handling.
        }
    }

    @Test
    public void testGetQueueSize() {
        MinimalAsyncAppender appender = new MinimalAsyncAppender();

        // The default queue size defined in AsyncAppenderBase is 256.
        assertEquals("Default queue size should be 256", 256, appender.getQueueSize());

        // Change the queue size via the public setter and verify the getter reflects it.
        appender.setQueueSize(42);
        assertEquals("Queue size after setter should be 42", 42, appender.getQueueSize());
    }
}
