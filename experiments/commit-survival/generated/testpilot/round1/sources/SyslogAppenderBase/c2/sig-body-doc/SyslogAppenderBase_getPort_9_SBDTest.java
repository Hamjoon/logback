package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_SBDTest {

    @Test
    public void testGetPort() {
        // Verify the default port (Logback uses 514 as the default)
        SyslogAppenderBase<Object> defaultAppender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };
        assertEquals("Default port should be 514", 514, defaultAppender.getPort());

        // Verify that a custom port set via the setter is returned correctly
        SyslogAppenderBase<Object> customAppender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };
        customAppender.setPort(12345);
        assertEquals("Custom port should be 12345", 12345, customAppender.getPort());
    }
}
