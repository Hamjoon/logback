package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Tests for {@link SyslogAppenderBase#setSyslogHost(String)}.
 */
public class SyslogAppenderBase_setSyslogHost_6_STest {

    @Test
    public void testSetSyslogHost() throws UnknownHostException {
        // Create a concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // 1. Valid host – "localhost"
        String validHost = "localhost";
        appender.setSyslogHost(validHost);
        assertEquals("Syslog host should be stored unchanged", validHost, appender.getSyslogHost());

        InetAddress expectedAddress = InetAddress.getByName(validHost);
        assertNotNull("Resolved address must not be null for a valid host", appender.getSyslogHostAddress());
        assertEquals("Resolved address should match InetAddress.getByName()", expectedAddress, appender.getSyslogHostAddress());

        // 2. Null host – should clear both fields
        appender.setSyslogHost(null);
        assertNull("Syslog host should be null after setting null", appender.getSyslogHost());
        assertNull("Syslog host address should be null after setting null", appender.getSyslogHostAddress());

        // 3. Invalid host – address resolution fails, address should be null but host kept
        String invalidHost = "nonexistent.invalid.host";
        appender.setSyslogHost(invalidHost);
        assertEquals("Syslog host should retain the supplied invalid value", invalidHost, appender.getSyslogHost());
        assertNull("Syslog host address must be null when host cannot be resolved", appender.getSyslogHostAddress());
    }
}
