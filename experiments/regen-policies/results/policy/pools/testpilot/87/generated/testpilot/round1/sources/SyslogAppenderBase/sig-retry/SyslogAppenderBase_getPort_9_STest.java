package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_STest {

    /**
     * Minimal concrete implementation of the abstract {@link SyslogAppenderBase}.
     * Only the abstract methods are implemented with trivial behaviour suitable
     * for the unit‑test.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        /** The layout is irrelevant for this test, so we simply return {@code null}. */
        @Override
        public Layout<Object> buildLayout() {
            return null;
        }

        /**
         * Provide a dummy severity for the abstract method.  The concrete value
         * does not matter for the {@code getPort()} test, we just need a valid
         * return value.
         */
        @Override
        protected Severity getSeverityForEvent(Object eventObject) {
            return Severity.INFO;
        }
    }

    @Test
    public void testGetPort() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // Capture the default port that the appender is initialised with.
        int defaultPort = appender.getPort();

        // The default port should be a positive number (typical syslog ports are >0).
        assertTrue("Default port should be positive", defaultPort > 0);

        // Change the port and verify that the getter reflects the new value.
        int customPort = 12345;
        appender.setPort(customPort);
        assertEquals(customPort, appender.getPort());
    }
}
