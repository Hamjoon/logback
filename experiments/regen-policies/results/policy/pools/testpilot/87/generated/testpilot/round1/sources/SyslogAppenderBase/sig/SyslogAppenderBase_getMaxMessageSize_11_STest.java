package ch.qos.logback.core.net;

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

            @Override
            public void start() {
                // No‑op for testing
            }
        };

        // 1. Verify the default max message size is the constant defined by CoreConstants
        assertEquals("Default maxMessageSize should match CoreConstants.DEFAULT_MAX_MESSAGE_SIZE",
                CoreConstants.DEFAULT_MAX_MESSAGE_SIZE, appender.getMaxMessageSize());

        // 2. Change the max message size and verify the getter reflects the new value
        int customSize = 2048;
        appender.setMaxMessageSize(customSize);
        assertEquals("After setting, maxMessageSize should return the value that was set",
                customSize, appender.getMaxMessageSize());
    }
}
