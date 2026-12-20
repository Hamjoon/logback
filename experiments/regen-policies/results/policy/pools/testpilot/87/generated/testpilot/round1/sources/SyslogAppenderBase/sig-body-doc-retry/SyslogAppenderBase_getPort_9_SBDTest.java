package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_SBDTest {

    @Test
    public void testGetPort() {
        // Create a concrete instance of the generic SyslogAppenderBase by
        // providing a minimal implementation of the abstract method.
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // For the purpose of this test the severity is irrelevant.
                return 0;
            }
        };

        // Verify the default port (as defined by Logback – 514).
        int defaultPort = appender.getPort();
        assertEquals("Default port should be Logback's standard syslog port (514)",
                514, defaultPort);

        // Change the port and verify that getPort reflects the new value.
        int customPort = 12345;
        appender.setPort(customPort);
        assertEquals("Port after setPort should be the value that was set",
                customPort, appender.getPort());
    }
}
