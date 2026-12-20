package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getQueueSize_6_SBTest {

    // Minimal concrete implementation of AsyncAppenderBase for testing purposes.
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op: we only need a concrete class to instantiate.
        }
    }

    @Test
    public void testGetQueueSize() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Verify the default queue size defined by AsyncAppenderBase (256).
        assertEquals("Default queue size should be 256", 256, appender.getQueueSize());

        // Change the queue size and verify the getter reflects the new value.
        appender.setQueueSize(512);
        assertEquals("Queue size should reflect the value set via setQueueSize()", 512, appender.getQueueSize());
    }
}
