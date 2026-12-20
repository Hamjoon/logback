package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_SDTest {

    @Test
    public void testGetPort() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            public Layout<Object> buildLayout() {
                // Layout is not needed for this test
                return null;
            }

            @Override
            protected void append(Object eventObject) {
                // No‑op for testing getPort()
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity; the actual value is irrelevant for this test
                return 0;
            }
        };

        // Verify the default port (hard‑coded to the value defined in CoreConstants)
        int defaultPort = 514; // CoreConstants.SYSLOG_DEFAULT_PORT
        assertEquals(defaultPort, appender.getPort());

        // Change the port and verify that getPort() reflects the new value
        int customPort = 12345;
        appender.setPort(customPort);
        assertEquals(customPort, appender.getPort());
    }
}
