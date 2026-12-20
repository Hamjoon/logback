package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getMaxMessageSize_11_SBTest {

    @Test
    public void testGetMaxMessageSize() {
        // Create a concrete instance of the abstract SyslogAppenderBase using an anonymous subclass.
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing purposes.
            }

            @Override
            public void start() {
                // No‑op for testing purposes.
            }

            @Override
            protected Severity getSeverityForEvent(Object eventObject) {
                // Return a default severity; the actual value is irrelevant for this test.
                return Severity.INFO;
            }
        };

        // By default the maxMessageSize should be a positive value (the default defined by the library).
        int defaultSize = appender.getMaxMessageSize();
        assertTrue("Default maxMessageSize should be positive", defaultSize > 0);

        // Change the maxMessageSize using the public setter and verify the getter reflects the change.
        int newSize = 2048;
        appender.setMaxMessageSize(newSize);
        assertEquals("maxMessageSize should be updated after calling setMaxMessageSize",
                newSize, appender.getMaxMessageSize());
    }
}
