package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#getSyslogHost()}.
 */
public class SyslogAppenderBase_getSyslogHost_5_SDTest {

    @Test
    public void testGetSyslogHost() {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the syslogHost should be null.
        assertNull("Default syslogHost should be null", appender.getSyslogHost());

        // Set a normal host name and verify the getter returns it.
        String host = "example.com";
        appender.setSyslogHost(host);
        assertEquals("Getter should return the host that was set", host, appender.getSyslogHost());

        // Set an empty string and verify the getter reflects the change.
        appender.setSyslogHost("");
        assertEquals("Getter should return empty string when set to empty", "", appender.getSyslogHost());

        // Set a numeric IP address and verify.
        String ip = "192.168.0.1";
        appender.setSyslogHost(ip);
        assertEquals("Getter should return the IP address that was set", ip, appender.getSyslogHost());
    }
}
