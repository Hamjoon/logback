package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getQueueSize_7_STest {

    @Test
    public void testGetQueueSize() {
        // Create a minimal concrete implementation of the abstract AsyncAppenderBase
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // Verify the default queue size (Logback's default is 256)
        int defaultQueueSize = appender.getQueueSize();
        assertEquals("Default queue size should be 256", 256, defaultQueueSize);

        // Change the queue size and verify the getter reflects the new value
        appender.setQueueSize(10);
        assertEquals("Queue size should reflect the value set via setQueueSize", 10, appender.getQueueSize());
    }
}
