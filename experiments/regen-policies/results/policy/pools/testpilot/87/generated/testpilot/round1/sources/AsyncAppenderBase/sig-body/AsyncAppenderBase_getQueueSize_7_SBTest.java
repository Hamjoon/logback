package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getQueueSize_7_SBTest {

    @Test
    public void testGetQueueSize() {
        // Create a minimal concrete AsyncAppenderBase instance
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // Verify the default queue size is a positive value (Logback defaults to 256)
        int defaultSize = appender.getQueueSize();
        assertTrue("Default queue size should be positive", defaultSize > 0);

        // Change the queue size and verify the getter reflects the new value
        int newSize = 123;
        appender.setQueueSize(newSize);
        assertEquals("Queue size should be updated to the value set via setQueueSize",
                     newSize, appender.getQueueSize());
    }
}
