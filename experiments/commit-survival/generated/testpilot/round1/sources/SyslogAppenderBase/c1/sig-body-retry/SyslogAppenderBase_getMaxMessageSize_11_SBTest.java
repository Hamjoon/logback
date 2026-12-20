package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getMaxMessageSize_11_SBTest {

    @Test
    public void testGetMaxMessageSize() {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            public String getRemoteHost() {
                return "localhost";
            }

            @Override
            public int getPort() {
                return 514;
            }

            @Override
            public String getFacility() {
                return "USER";
            }

            @Override
            public String getSuffixPattern() {
                return null;
            }

            @Override
            public int getSeverityForEvent(Object event) {
                // Simple stub implementation for testing purposes
                return 0;
            }
        };

        // Capture the default value (should be CoreConstants.DEFAULT_MAX_MESSAGE_SIZE)
        int defaultSize = appender.getMaxMessageSize();

        // Change the max message size and verify the getter reflects the change
        int newSize = 2048;
        appender.setMaxMessageSize(newSize);
        assertEquals("Getter should return the value set via setter", newSize, appender.getMaxMessageSize());

        // Ensure the default value is different from the new value (sanity check)
        assertNotEquals("Default size should differ from the new size", defaultSize, newSize);
    }
}
