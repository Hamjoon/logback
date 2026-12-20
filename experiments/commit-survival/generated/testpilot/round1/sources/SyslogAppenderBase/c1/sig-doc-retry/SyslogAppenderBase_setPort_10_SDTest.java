package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setPort_10_SDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise the {@code setPort(int)} method.
     *
     * The abstract methods {@code getSeverityForEvent} and {@code getMessageForEvent}
     * are implemented with simple stub logic because the test does not depend on
     * their behaviour.
     */
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: this dummy appender does not actually send anything.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (e.g., INFO). The exact value is irrelevant for this test.
            return SyslogAppenderBase.SEVERITY_INFO;
        }

        @Override
        protected String getMessageForEvent(Object eventObject) {
            // Return a placeholder message; the content is not used in the test.
            return "";
        }
    }

    @Test
    public void testSetPort() {
        DummySyslogAppender appender = new DummySyslogAppender();

        // Verify the default port (as defined by Logback) is 514.
        int defaultPort = appender.getPort();
        assertEquals("Default syslog port should be 514", 514, defaultPort);

        // Change the port to a non‑standard value and verify the setter works.
        int newPort = 12345;
        appender.setPort(newPort);
        assertEquals("Port should be updated to the value passed to setPort()", newPort, appender.getPort());
    }
}
