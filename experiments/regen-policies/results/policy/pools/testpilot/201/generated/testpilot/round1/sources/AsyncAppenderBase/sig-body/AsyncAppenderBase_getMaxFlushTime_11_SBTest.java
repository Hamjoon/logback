package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getMaxFlushTime_11_SBTest {

    @Test
    public void testGetMaxFlushTime() {
        // Create a concrete instance of the abstract AsyncAppenderBase
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // Verify the default value (Logback defines it as 0 by default)
        int defaultFlushTime = appender.getMaxFlushTime();
        assertEquals("Default maxFlushTime should be 0", 0, defaultFlushTime);

        // Change the maxFlushTime and verify the getter reflects the new value
        int newFlushTime = 1234;
        appender.setMaxFlushTime(newFlushTime);
        assertEquals("maxFlushTime should be updated to the value set via setter",
                newFlushTime, appender.getMaxFlushTime());
    }
}
