package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSyslogHost_5_STest {

    @Test
    public void testGetSyslogHost() {
        // Create a concrete instance of the abstract SyslogAppenderBase using an anonymous subclass
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // 1. Verify the default syslog host is CoreConstants.DEFAULT_HOST ("localhost")
        assertEquals("Default syslog host should be CoreConstants.DEFAULT_HOST",
                CoreConstants.DEFAULT_HOST, appender.getSyslogHost());

        // 2. Set a custom host and verify the getter returns the new value
        String customHost = "my-syslog.example.com";
        appender.setSyslogHost(customHost);
        assertEquals("Syslog host should reflect the value set via setSyslogHost",
                customHost, appender.getSyslogHost());

        // 3. Setting the host to null should result in a null return (no defensive defaulting)
        appender.setSyslogHost(null);
        assertNull("Syslog host should be null after setting it to null", appender.getSyslogHost());
    }
}
