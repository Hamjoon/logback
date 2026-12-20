package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_SBTest {

    @Test
    public void testGetPort() {
        // Create a SyslogAppenderBase instance with a generic type (Object is sufficient for the test)
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<>();

        // Verify the default port (as defined by CoreConstants)
        assertEquals(CoreConstants.SYSLOG_DEFAULT_PORT, appender.getPort());

        // Change the port using the public setter and verify the getter reflects the change
        int customPort = 12345;
        appender.setPort(customPort);
        assertEquals(customPort, appender.getPort());
    }
}
