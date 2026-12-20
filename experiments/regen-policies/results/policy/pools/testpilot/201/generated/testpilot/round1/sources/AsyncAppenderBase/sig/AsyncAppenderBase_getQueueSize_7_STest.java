package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getQueueSize_7_STest {

    @Test
    public void testGetQueueSize() {
        // Create a concrete instance of the abstract AsyncAppenderBase
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing purposes
            }
        };

        // Set a custom queue size and verify that getQueueSize returns it
        int expectedQueueSize = 123;
        appender.setQueueSize(expectedQueueSize);
        assertEquals("The queue size returned by getQueueSize() should match the value set via setQueueSize()", 
                     expectedQueueSize, appender.getQueueSize());
    }
}
