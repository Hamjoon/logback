package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_setQueueSize_7_SBTest {

    @Test
    public void testSetQueueSize() {
        // Create a minimal concrete instance of the abstract AsyncAppenderBase
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // Verify the default queue size (as defined in AsyncAppenderBase)
        int defaultSize = appender.getQueueSize();
        assertTrue("Default queue size should be positive", defaultSize > 0);

        // Change the queue size and verify the change took effect
        int newSize = 512;
        appender.setQueueSize(newSize);
        assertEquals("Queue size should be updated to the value set via setQueueSize",
                     newSize, appender.getQueueSize());
    }
}
