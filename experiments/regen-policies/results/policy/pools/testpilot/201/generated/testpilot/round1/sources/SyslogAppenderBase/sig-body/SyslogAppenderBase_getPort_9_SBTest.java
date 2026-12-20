package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_SBTest {

    @Test
    public void testGetPort() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override public String getRemoteHost() { return null; }
            @Override public String getFacility() { return null; }
            @Override public String getSuffixPattern() { return null; }
            @Override public Layout<Object> getLayout() { return null; }
        };

        // Verify the default port (Logback uses CoreConstants.SYSLOG_PORT = 514)
        assertEquals(CoreConstants.SYSLOG_PORT, appender.getPort());

        // Change the port and verify that getPort reflects the new value
        int customPort = 12345;
        appender.setPort(customPort);
        assertEquals(customPort, appender.getPort());
    }
}
