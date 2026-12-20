package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setSyslogHost_6_SBTest {

    @Test
    public void testSetSyslogHost() {
        // Create a concrete instance of the generic SyslogAppenderBase.
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {};

        // Verify the default host is non‑null (Logback defaults to "localhost").
        String defaultHost = appender.getSyslogHost();
        assertNotNull("Default syslog host should not be null", defaultHost);

        // Change the host to a custom value and verify the setter worked.
        String newHost = "192.168.1.100";
        appender.setSyslogHost(newHost);
        assertEquals("Syslog host should be updated to the new value", newHost, appender.getSyslogHost());

        // Setting the host to null should be reflected by the getter.
        appender.setSyslogHost(null);
        assertNull("Syslog host should be null after setting null", appender.getSyslogHost());
    }
}
