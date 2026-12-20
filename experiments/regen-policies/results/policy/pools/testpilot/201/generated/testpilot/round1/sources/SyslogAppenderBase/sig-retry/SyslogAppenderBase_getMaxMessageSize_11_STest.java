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
            protected Severity getSeverityForEvent(Object eventObject) {
                // Return a dummy severity – the actual value is irrelevant for this test
                return Severity.INFO;
            }
        };

        // Verify the default max message size (Logback's default is 1024 bytes)
        int defaultSize = appender.getMaxMessageSize();
        assertEquals("Default maxMessageSize should be 1024", 1024, defaultSize);

        // Change the max message size and verify the getter reflects the new value
        int newSize = 2048;
        appender.setMaxMessageSize(newSize);
        assertEquals("After setting, maxMessageSize should return the new value",
                newSize, appender.getMaxMessageSize());
    }
}
