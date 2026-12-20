package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#setPort(int)}.
 */
public class SyslogAppenderBase_setPort_10_SDTest {

    @Test
    public void testSetPort() {
        // Create a mock that calls real methods for a concrete instance of the abstract class.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify the default port (as defined in CoreConstants) is set initially.
        int defaultPort = ch.qos.logback.core.CoreConstants.SYSLOG_PORT_DEFAULT;
        assertEquals("Default port should be the constant value", defaultPort, appender.getPort());

        // Change the port using the method under test.
        int newPort = 12345;
        appender.setPort(newPort);

        // The getter should now return the new value.
        assertEquals("Port should be updated by setPort()", newPort, appender.getPort());
    }
}
