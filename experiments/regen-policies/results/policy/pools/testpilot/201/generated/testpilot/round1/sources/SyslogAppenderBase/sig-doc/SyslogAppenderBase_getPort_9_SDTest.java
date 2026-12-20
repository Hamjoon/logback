package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_SDTest {

    @Test
    public void testGetPort() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected Layout<Object> buildLayout() {
                // Layout is not needed for this test
                return null;
            }

            @Override
            protected void append(Object eventObject) {
                // No-op for testing getPort()
            }
        };

        // Verify the default port (as defined in CoreConstants)
        assertEquals(CoreConstants.SYSLOG_DEFAULT_PORT, appender.getPort());

        // Change the port and verify that getPort() reflects the new value
        int customPort = 12345;
        appender.setPort(customPort);
        assertEquals(customPort, appender.getPort());
    }
}
