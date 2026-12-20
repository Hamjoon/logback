package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setSyslogHost_6_STest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise {@code setSyslogHost(String)}.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the host handling logic.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default syslog severity (INFO = 6) – the actual value is irrelevant for this test.
            return 6;
        }
    }

    @Test
    public void testSetSyslogHost() {
        TestAppender appender = new TestAppender();

        // Verify the default value defined by Logback (normally "localhost").
        assertEquals("localhost", appender.getSyslogHost());

        // Change the host to a regular hostname and verify the change.
        String newHost = "syslog.example.com";
        appender.setSyslogHost(newHost);
        assertEquals(newHost, appender.getSyslogHost());

        // Change the host to an IP address string and verify.
        String ipHost = "10.0.0.42";
        appender.setSyslogHost(ipHost);
        assertEquals(ipHost, appender.getSyslogHost());

        // Setting the host to {@code null} should result in a {@code null} value.
        appender.setSyslogHost(null);
        assertNull(appender.getSyslogHost());
    }
}
