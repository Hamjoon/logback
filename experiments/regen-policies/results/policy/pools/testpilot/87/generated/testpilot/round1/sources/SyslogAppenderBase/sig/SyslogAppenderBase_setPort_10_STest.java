package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setPort_10_STest {

    // Minimal concrete subclass of the abstract SyslogAppenderBase to allow instantiation.
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes.
        }
    }

    @Test
    public void testSetPort() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // Verify the default port is the one defined in CoreConstants.
        assertEquals("Default port should be the syslog default",
                CoreConstants.SYSLOG_DEFAULT_PORT, appender.getPort());

        // Change the port using the method under test.
        int newPort = 12345;
        appender.setPort(newPort);

        // Verify that the port was correctly updated.
        assertEquals("Port should be updated to the value passed to setPort",
                newPort, appender.getPort());
    }
}
