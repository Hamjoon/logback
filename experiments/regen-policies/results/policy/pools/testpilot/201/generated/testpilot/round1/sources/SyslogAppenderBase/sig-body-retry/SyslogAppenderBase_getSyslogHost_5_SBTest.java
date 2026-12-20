package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSyslogHost_5_SBTest {

    @Test
    public void testGetSyslogHost() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity value; the actual value is irrelevant for this test
                return 0;
            }
        };

        // 1. Verify the default value is null
        assertNull("Default syslogHost should be null", appender.getSyslogHost());

        // 2. Set a host name and verify the getter returns the same value
        String expectedHost = "my.syslog.host";
        appender.setSyslogHost(expectedHost);
        assertEquals("Getter should return the value set via setter", expectedHost, appender.getSyslogHost());
    }
}
