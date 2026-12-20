package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_SBDTest {

    @Test
    public void testGetPort() {
        // Create a concrete instance of the generic SyslogAppenderBase.
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {};

        // Verify the default port (as defined by CoreConstants).
        int defaultPort = appender.getPort();
        assertEquals("Default port should match CoreConstants.SYSLOG_DEFAULT_PORT",
                CoreConstants.SYSLOG_DEFAULT_PORT, defaultPort);

        // Change the port and verify that getPort reflects the new value.
        int customPort = 12345;
        appender.setPort(customPort);
        assertEquals("Port after setPort should be the value that was set",
                customPort, appender.getPort());
    }
}
