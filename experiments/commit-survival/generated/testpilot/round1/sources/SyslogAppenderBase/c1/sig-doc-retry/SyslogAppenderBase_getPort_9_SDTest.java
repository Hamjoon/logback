package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_SDTest {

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
        protected Severity getSeverityForEvent(Object eventObject) {
            // Return a default severity for the purpose of the test
            return Severity.INFO;
        }
    }

    @Test
    public void testGetPort() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // Verify that the setter influences the getter.
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals("getPort() should return the value set via setPort()", expectedPort, appender.getPort());
    }
}
