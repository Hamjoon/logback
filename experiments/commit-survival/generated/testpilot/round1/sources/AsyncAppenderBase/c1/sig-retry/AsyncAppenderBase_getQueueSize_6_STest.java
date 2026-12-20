package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getQueueSize_6_STest {

    /**
     * Simple concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and exercise {@code getQueueSize()}.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the queue size handling.
        }
    }

    @Test
    public void testGetQueueSize() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // 1. Verify the default queue size defined by AsyncAppenderBase (256).
        assertEquals("Default queue size should be 256", 256, appender.getQueueSize());

        // 2. Change the queue size and verify the getter reflects the new value.
        int newSize = 42;
        appender.setQueueSize(newSize);
        assertEquals("Queue size after setter should match the value set", newSize, appender.getQueueSize());

        // 3. Provide a Context (required for start()) and start the appender.
        appender.setContext(new ContextBase());
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertEquals("Queue size after start should remain unchanged", newSize, appender.getQueueSize());

        // Clean up.
        appender.stop();
        assertFalse("Appender should be stopped", appender.isStarted());
    }
}
