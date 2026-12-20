package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSyslogHost_5_STest {

    // Minimal concrete implementation of the abstract SyslogAppenderBase
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes
        }
    }

    @Test
    public void testGetSyslogHost() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // 1. Verify the default syslog host (as defined by CoreConstants)
        assertEquals("Default syslog host should be CoreConstants.DEFAULT_HOST",
                CoreConstants.DEFAULT_HOST, appender.getSyslogHost());

        // 2. Change the syslog host and verify the getter reflects the new value
        String customHost = "my.custom.syslog.host";
        appender.setSyslogHost(customHost);
        assertEquals("Getter should return the host set via setSyslogHost",
                customHost, appender.getSyslogHost());
    }
}
