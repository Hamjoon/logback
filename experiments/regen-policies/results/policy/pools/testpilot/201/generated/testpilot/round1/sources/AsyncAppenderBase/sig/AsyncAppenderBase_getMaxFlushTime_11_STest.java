package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getMaxFlushTime_11_STest {

    @Test
    public void testGetMaxFlushTime() {
        // Create a minimal concrete AsyncAppenderBase instance
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }
        };

        // Verify the default maxFlushTime (Logback's default is 1000 ms)
        int defaultFlushTime = appender.getMaxFlushTime();
        assertEquals("Default maxFlushTime should be 1000 ms", 1000, defaultFlushTime);

        // Change the maxFlushTime and verify the getter reflects the new value
        int newFlushTime = 2500;
        appender.setMaxFlushTime(newFlushTime);
        assertEquals("maxFlushTime should reflect the value set via setMaxFlushTime",
                newFlushTime, appender.getMaxFlushTime());
    }
}
