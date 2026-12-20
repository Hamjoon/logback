package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_SDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise {@code getPort()} / {@code setPort(int)}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        @Override
        protected Encoder<Object> buildEncoder() {
            // Encoder is not required for the port test.
            return null;
        }

        @Override
        protected Layout<Object> buildLayout() {
            // Layout is not required for the port test.
            return null;
        }
    }

    @Test
    public void testGetPort() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // Verify the default port (as defined by CoreConstants).
        int defaultPort = appender.getPort();
        assertEquals("Default port should match CoreConstants.SYSLOG_PORT_DEFAULT",
                CoreConstants.SYSLOG_PORT_DEFAULT, defaultPort);

        // Change the port and verify that the getter reflects the new value.
        int customPort = 12345;
        appender.setPort(customPort);
        assertEquals("Port after setPort should be the value that was set",
                customPort, appender.getPort());
    }
}
