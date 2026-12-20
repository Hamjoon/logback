package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SyslogAppenderBase#setPort(int)}.
 */
public class SyslogAppenderBase_setPort_10_SBDTest {

    @Test
    public void testSetPort() throws Exception {
        // Create a real‑method mock of the abstract class.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = (SyslogAppenderBase<Object>)
                Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify the default port (the constant defined in CoreConstants)
        int defaultPort = CoreConstants.SYSLOG_PORT;
        Field portField = SyslogAppenderBase.class.getDeclaredField("port");
        portField.setAccessible(true);
        assertEquals("Default port should be CoreConstants.SYSLOG_PORT", defaultPort,
                portField.getInt(appender));

        // Change the port using the public setter.
        int newPort = 12345;
        appender.setPort(newPort);

        // Verify that the internal field was updated.
        assertEquals("Port should be updated by setPort()", newPort,
                portField.getInt(appender));
    }
}
