package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#getSyslogHost()}.
 */
public class SyslogAppenderBase_getSyslogHost_5_SBTest {

    @Test
    public void testGetSyslogHost() {
        // Create a mock of the abstract SyslogAppenderBase that calls real methods.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = (SyslogAppenderBase<Object>) Mockito.mock(
                SyslogAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Define the expected host name.
        String expectedHost = "my.syslog.server";

        // Use the public setter to set the host.
        appender.setSyslogHost(expectedHost);

        // Verify that the getter returns the same value that was set.
        String actualHost = appender.getSyslogHost();
        assertEquals("The syslog host returned by getSyslogHost() should match the value set via setSyslogHost()", 
                     expectedHost, actualHost);
    }
}
