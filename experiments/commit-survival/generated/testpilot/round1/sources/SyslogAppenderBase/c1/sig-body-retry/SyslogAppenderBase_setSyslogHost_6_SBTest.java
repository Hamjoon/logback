package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setSyslogHost_6_SBTest {

    // Minimal concrete implementation of the abstract SyslogAppenderBase
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (e.g., INFO = 6) for the purpose of the test
            return 6;
        }
    }

    @Test
    public void testSetSyslogHost() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // Verify default is null
        assertNull(appender.getSyslogHost());

        // Set a non‑null host and verify
        String host = "syslog.example.com";
        appender.setSyslogHost(host);
        assertEquals(host, appender.getSyslogHost());

        // Set null again and verify the field is cleared
        appender.setSyslogHost(null);
        assertNull(appender.getSyslogHost());
    }
}
