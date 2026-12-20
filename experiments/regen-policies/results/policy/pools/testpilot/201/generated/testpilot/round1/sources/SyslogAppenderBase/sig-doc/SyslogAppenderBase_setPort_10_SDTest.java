package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setPort_10_SDTest {

    // Minimal concrete subclass so we can instantiate the abstract SyslogAppenderBase
    private static class DummyAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }
    }

    @Test
    public void testSetPort() throws Exception {
        DummyAppender appender = new DummyAppender();

        // Access the protected 'port' field via reflection
        Field portField = SyslogAppenderBase.class.getDeclaredField("port");
        portField.setAccessible(true);

        // Verify the default port (as defined in CoreConstants)
        int defaultPort = (int) portField.get(appender);
        assertEquals("Default port should be the syslog default (514)",
                CoreConstants.SYSLOG_PORT_DEFAULT, defaultPort);

        // Change the port using the public setter
        int newPort = 12345;
        appender.setPort(newPort);

        // Verify that the internal field reflects the new value
        int actualPort = (int) portField.get(appender);
        assertEquals("Port should be updated to the value passed to setPort()", newPort, actualPort);
    }
}
