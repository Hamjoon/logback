package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_STest {

    @Test
    public void testGetPort() {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity (e.g., INFO = 6) – the actual value is irrelevant for this test
                return 6;
            }
        };

        // Verify the default port (Logback uses 514 as the default)
        assertEquals(514, appender.getPort());

        // Change the port and verify the getter reflects the new value
        int newPort = 12345;
        appender.setPort(newPort);
        assertEquals(newPort, appender.getPort());
    }
}
