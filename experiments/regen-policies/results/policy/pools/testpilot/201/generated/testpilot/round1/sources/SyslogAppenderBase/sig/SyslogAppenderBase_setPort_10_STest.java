package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link SyslogAppenderBase#setPort(int)}.
 */
public class SyslogAppenderBase_setPort_10_STest {

    /**
     * Verifies that {@code setPort(int)} correctly updates the internal {@code port}
     * field of a {@link SyslogAppenderBase} instance.
     */
    @Test
    public void testSetPort() throws Exception {
        // Create a concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            public String getRemoteHost() {
                return "localhost";
            }

            @Override
            public String getFacility() {
                return "USER";
            }

            @Override
            public String getSuffixPattern() {
                return "%msg";
            }
        };

        // Access the protected 'port' field via reflection
        Field portField = SyslogAppenderBase.class.getDeclaredField("port");
        portField.setAccessible(true);

        // Verify the default port (as defined in CoreConstants)
        int defaultPort = (int) portField.get(appender);
        assertEquals("Default port should be the Syslog default",
                CoreConstants.SYSLOG_DEFAULT_PORT, defaultPort);

        // Change the port using the method under test
        int newPort = 12345;
        appender.setPort(newPort);

        // Verify that the internal field reflects the new value
        int actualPort = (int) portField.get(appender);
        assertEquals("Port should be updated to the value passed to setPort()", newPort, actualPort);
    }
}
