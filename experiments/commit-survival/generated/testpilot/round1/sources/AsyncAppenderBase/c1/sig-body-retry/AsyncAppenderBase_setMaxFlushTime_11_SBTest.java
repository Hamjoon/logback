package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_setMaxFlushTime_11_SBTest {

    @Test
    public void testSetMaxFlushTime() {
        // Create a minimal concrete AsyncAppenderBase instance
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // Verify default value (Logback default is 1000)
        int defaultValue = appender.getMaxFlushTime();
        assertEquals("Default maxFlushTime should be 1000", 1000, defaultValue);

        // Set a positive flush time and verify
        int newFlushTime = 1234;
        appender.setMaxFlushTime(newFlushTime);
        assertEquals("maxFlushTime should be updated to the value set",
                newFlushTime, appender.getMaxFlushTime());

        // Set zero and verify
        appender.setMaxFlushTime(0);
        assertEquals("maxFlushTime should accept zero", 0, appender.getMaxFlushTime());

        // Set a negative value (Logback does not guard against it) and verify
        int negativeFlushTime = -500;
        appender.setMaxFlushTime(negativeFlushTime);
        assertEquals("maxFlushTime should reflect negative values as set",
                negativeFlushTime, appender.getMaxFlushTime());
    }
}
