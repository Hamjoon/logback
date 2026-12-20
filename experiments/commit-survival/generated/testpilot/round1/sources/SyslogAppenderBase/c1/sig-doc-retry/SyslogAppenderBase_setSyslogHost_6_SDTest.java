package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setSyslogHost_6_SDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise {@code setSyslogHost(String)}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the host‑setting behaviour.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (e.g., INFO = 6) – the actual value is irrelevant for this test.
            return 6;
        }
    }

    @Test
    public void testSetSyslogHost() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // Initially the host should be {@code null}
        assertNull("Initial syslogHost should be null", appender.getSyslogHost());

        // Set a regular host name and verify it is stored correctly
        String host = "syslog.example.org";
        appender.setSyslogHost(host);
        assertEquals("syslogHost should be set to the provided value", host, appender.getSyslogHost());

        // Setting the host to {@code null} should clear the field
        appender.setSyslogHost(null);
        assertNull("syslogHost should be null after setting null", appender.getSyslogHost());

        // Setting the host to an empty string should store the empty string
        appender.setSyslogHost("");
        assertEquals("syslogHost should be an empty string after setting \"\"", "", appender.getSyslogHost());
    }
}
