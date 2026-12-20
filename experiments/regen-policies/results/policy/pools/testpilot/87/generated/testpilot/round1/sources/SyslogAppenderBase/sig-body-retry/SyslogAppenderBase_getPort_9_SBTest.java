package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_SBTest {

    @Test
    public void testGetPort() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity value for the test
                return 0;
            }
        };

        // Verify the default port (should be 0 as per Logback's default)
        assertEquals(0, appender.getPort());

        // Set a custom port and verify that getPort returns the same value
        int expectedPort = 514;
        appender.setPort(expectedPort);
        assertEquals(expectedPort, appender.getPort());
    }
}
