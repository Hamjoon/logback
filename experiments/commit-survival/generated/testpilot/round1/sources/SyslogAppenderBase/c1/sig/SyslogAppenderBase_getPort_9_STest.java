package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        };

        // Verify the default port (as defined by CoreConstants)
        int defaultPort = CoreConstants.SYSLOG_DEFAULT_PORT;
        assertEquals("Default port should match CoreConstants.SYSLOG_DEFAULT_PORT", defaultPort, appender.getPort());

        // Change the port using the public setter and verify the getter reflects the change
        int customPort = 12345;
        appender.setPort(customPort);
        assertEquals("Port after setPort should be the value that was set", customPort, appender.getPort());
    }
}
