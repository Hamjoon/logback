package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getQueueSize_6_STest {

    @Test
    public void testGetQueueSize() {
        // Create a minimal concrete instance of the abstract AsyncAppenderBase
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }
        };

        // Verify that the default queue size is a positive integer
        int defaultSize = appender.getQueueSize();
        assertTrue("Default queue size should be positive", defaultSize > 0);

        // Change the queue size and verify that the getter reflects the new value
        int newSize = 123;
        appender.setQueueSize(newSize);
        assertEquals("Queue size should reflect the value set via setQueueSize",
                     newSize, appender.getQueueSize());
    }
}
