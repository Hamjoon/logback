package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_SDTest {

    @Test
    public void testGetPort() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            public void start() {
                // no‑op for testing
            }

            @Override
            public void stop() {
                // no‑op for testing
            }
        };

        // Verify the default port (as defined in CoreConstants)
        assertEquals(CoreConstants.SYSLOG_DEFAULT_PORT, appender.getPort());

        // Change the port and verify that the getter reflects the new value
        int customPort = 12345;
        appender.setPort(customPort);
        assertEquals(customPort, appender.getPort());
    }
}
