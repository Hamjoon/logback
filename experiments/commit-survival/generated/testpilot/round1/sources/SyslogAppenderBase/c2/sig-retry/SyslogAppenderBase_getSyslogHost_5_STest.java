package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#getSyslogHost()}.
 */
public class SyslogAppenderBase_getSyslogHost_5_STest {

    @Test
    public void testGetSyslogHost() {
        // Create a real‑method mock of the abstract class.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = (SyslogAppenderBase<Object>)
                Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. Verify the default value (as defined by Logback – "localhost").
        assertEquals("Default syslog host should be \"localhost\"",
                "localhost", appender.getSyslogHost());

        // 2. Change the host and verify the getter reflects the change.
        String newHost = "my.syslog.server";
        appender.setSyslogHost(newHost);
        assertEquals("Getter should return the host set via setSyslogHost",
                newHost, appender.getSyslogHost());
    }
}
