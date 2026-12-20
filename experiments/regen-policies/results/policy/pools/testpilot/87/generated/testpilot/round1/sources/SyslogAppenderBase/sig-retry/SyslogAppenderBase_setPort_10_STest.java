package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setPort_10_STest {

    /**
     * Minimal concrete subclass of the abstract {@link SyslogAppenderBase}
     * that implements the required abstract methods so the class can be
     * instantiated in the test.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in testing the port handling.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (INFO) – the actual value is irrelevant for this test.
            return SyslogAppenderBase.SEVERITY_INFO;
        }
    }

    @Test
    public void testSetPort() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // Verify the default port is the one defined in SyslogAppenderBase.
        assertEquals("Default port should be the syslog default",
                SyslogAppenderBase.DEFAULT_PORT, appender.getPort());

        // Change the port using the method under test.
        int newPort = 12345;
        appender.setPort(newPort);

        // Verify that the port was correctly updated.
        assertEquals("Port should be updated to the value passed to setPort",
                newPort, appender.getPort());
    }
}
