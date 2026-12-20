package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setPort_10_SBDTest {

    /**
     * Concrete subclass of {@link SyslogAppenderBase} so that we can instantiate it.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        public void start() {
            // No‑op for testing
        }

        @Override
        public void stop() {
            // No‑op for testing
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (INFO = 6) – the actual value is irrelevant for this test.
            return 6;
        }
    }

    @Test
    public void testSetPort() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // Verify the default port (as defined by SyslogAppenderBase) is 514
        int defaultPort = appender.getPort();
        assertEquals("Default port should be 514", 514, defaultPort);

        // Change the port and verify the change is reflected
        int newPort = 12345;
        appender.setPort(newPort);
        assertEquals("Port should be updated to the value passed to setPort()", newPort, appender.getPort());
    }
}
