package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getQueueSize_6_SBTest {

    @Test
    public void testGetQueueSize() {
        // Create a minimal concrete AsyncAppenderBase instance
        AsyncAppenderBase<String> appender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing
            }
        };

        // Verify the default queue size is a positive number (Logback defaults to 256)
        int defaultSize = appender.getQueueSize();
        assertTrue("Default queue size should be greater than zero", defaultSize > 0);

        // Change the queue size and verify the getter reflects the new value
        int newSize = 123;
        appender.setQueueSize(newSize);
        assertEquals("Queue size should match the value set via setQueueSize", newSize, appender.getQueueSize());
    }
}
