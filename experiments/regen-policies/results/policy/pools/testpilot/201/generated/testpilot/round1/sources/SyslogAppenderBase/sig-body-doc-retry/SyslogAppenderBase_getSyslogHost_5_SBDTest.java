package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSyslogHost_5_SBDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise the {@code getSyslogHost()} method.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to send anything to a syslog server.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (INFO = 6 per RFC 5424) – the actual value
            // is irrelevant for this test.
            return 6;
        }
    }

    @Test
    public void testGetSyslogHost() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // By default the syslog host should be {@code null}.
        assertNull("Default syslogHost should be null", appender.getSyslogHost());

        // Set a specific host and verify that the getter returns the same value.
        String expectedHost = "192.168.1.100";
        appender.setSyslogHost(expectedHost);
        assertEquals("Getter should return the value set via setSyslogHost",
                     expectedHost, appender.getSyslogHost());
    }
}
