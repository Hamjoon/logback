package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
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
        };

        // Verify the default max message size (as defined in CoreConstants)
        int defaultSize = appender.getMaxMessageSize();
        assertEquals("Default maxMessageSize should match CoreConstants.DEFAULT_MAX_MESSAGE_SIZE",
                CoreConstants.DEFAULT_MAX_MESSAGE_SIZE, defaultSize);

        // Change the max message size and verify the getter reflects the new value
        int newSize = 2048;
        appender.setMaxMessageSize(newSize);
        assertEquals("After setting, maxMessageSize should return the new value", newSize,
                appender.getMaxMessageSize());
    }
}
