package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSyslogHost_5_SBDTest {

    @Test
    public void testGetSyslogHost() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity; the actual value is irrelevant for this test
                return 0;
            }
        };

        // By default the syslogHost should be null
        assertNull("Default syslogHost should be null", appender.getSyslogHost());

        // Set a host name and verify the getter returns the same value
        String expectedHost = "myhost.example.com";
        appender.setSyslogHost(expectedHost);
        assertEquals("Getter should return the value set via setter", expectedHost, appender.getSyslogHost());
    }
}
