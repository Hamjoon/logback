package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link SyslogAppenderBase#setPort(int)}.
 *
 * The original test failed because the minimal concrete subclass
 * {@code DummySyslogAppender} did not implement the abstract method
 * {@code getSeverityForEvent(Object)} required by {@link SyslogAppenderBase}.
 * This implementation now provides a simple stub that always returns
 * {@link SyslogAppenderBase.Severity#INFO}.
 */
public class SyslogAppenderBase_setPort_10_SBDTest {

    @Test
    public void testSetPort() {
        // Create a concrete instance of the abstract SyslogAppenderBase
        DummySyslogAppender appender = new DummySyslogAppender();

        // Verify the default port (as defined by Logback) is 514
        assertEquals("Default port should be 514", 514, appender.getPort());

        // Change the port and verify the setter worked
        int newPort = 12345;
        appender.setPort(newPort);
        assertEquals("Port should be updated to the value passed to setPort()", newPort, appender.getPort());
    }

    /**
     * Minimal concrete subclass of {@link SyslogAppenderBase} required for testing.
     * The generic type parameter is {@code Object} because the actual event type
     * is irrelevant for this test.
     */
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the class to be instantiable.
        }

        @Override
        protected Severity getSeverityForEvent(Object eventObject) {
            // For the purpose of this test the severity is irrelevant;
            // we simply return INFO.
            return Severity.INFO;
        }
    }
}
