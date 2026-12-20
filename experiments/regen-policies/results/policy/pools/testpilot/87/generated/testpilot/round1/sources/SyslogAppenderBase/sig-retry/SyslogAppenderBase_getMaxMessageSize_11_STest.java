package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getMaxMessageSize_11_STest {

    @Test
    public void testGetMaxMessageSize() {
        // Create a concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            public void start() {
                // No‑op for testing
            }

            @Override
            protected Severity getSeverityForEvent(Object eventObject) {
                // Return a default severity – the actual value is irrelevant for this test
                return Severity.INFO;
            }
        };

        // 1. Verify the default max message size is a positive value (the exact constant
        //    may differ between Logback versions, so we only assert it is sensible).
        int defaultSize = appender.getMaxMessageSize();
        assertTrue("Default maxMessageSize should be a positive integer", defaultSize > 0);

        // 2. Change the max message size and verify the getter reflects the new value
        int customSize = 2048;
        appender.setMaxMessageSize(customSize);
        assertEquals("After setting, maxMessageSize should return the value that was set",
                customSize, appender.getMaxMessageSize());
    }
}
