package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSyslogHost_5_STest {

    // Minimal concrete implementation of the abstract SyslogAppenderBase
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return INFO severity (value 6) – any valid severity is acceptable for the test
            return 6;
        }
    }

    @Test
    public void testGetSyslogHost() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // 1. Verify the default syslog host is non‑null (the exact default value is defined by the implementation)
        String defaultHost = appender.getSyslogHost();
        assertNotNull("Default syslog host should not be null", defaultHost);

        // 2. Change the syslog host and verify the getter reflects the new value
        String customHost = "my.custom.syslog.host";
        appender.setSyslogHost(customHost);
        assertEquals("Getter should return the host set via setSyslogHost",
                customHost, appender.getSyslogHost());
    }
}
