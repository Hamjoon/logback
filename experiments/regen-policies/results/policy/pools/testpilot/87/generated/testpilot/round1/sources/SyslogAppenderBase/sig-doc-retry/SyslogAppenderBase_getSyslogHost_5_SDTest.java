package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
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

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity; the actual value is irrelevant for this test
                return 0;
            }
        };

        // Verify the default syslog host (Logback defaults to localhost)
        assertEquals("localhost", appender.getSyslogHost());

        // Change the syslog host and verify the getter reflects the new value
        String customHost = "myhost.example.com";
        appender.setSyslogHost(customHost);
        assertEquals(customHost, appender.getSyslogHost());
    }
}
