package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSyslogHost_5_SDTest {

    @Test
    public void testGetSyslogHost() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing purposes
            }
        };

        // Verify the default syslog host (Logback defaults to localhost)
        assertEquals(CoreConstants.LOCALHOST, appender.getSyslogHost());

        // Change the syslog host and verify the getter reflects the new value
        String customHost = "myhost.example.com";
        appender.setSyslogHost(customHost);
        assertEquals(customHost, appender.getSyslogHost());
    }
}
