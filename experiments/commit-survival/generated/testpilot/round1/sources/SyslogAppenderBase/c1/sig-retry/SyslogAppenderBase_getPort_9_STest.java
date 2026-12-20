package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SyslogAppenderBase#getPort()}.
 */
public class SyslogAppenderBase_getPort_9_STest {

    @Test
    public void testGetPort() {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Dummy implementation – not relevant for this test
                return 0;
            }
        };

        // Verify the default port (SyslogAppenderBase defaults to 514)
        int expectedDefaultPort = 514;
        assertEquals("Default port should be 514", expectedDefaultPort, appender.getPort());

        // Change the port using the public setter and verify the getter reflects the change
        int customPort = 12345;
        appender.setPort(customPort);
        assertEquals("Port after setPort should be the value that was set", customPort, appender.getPort());
    }
}
