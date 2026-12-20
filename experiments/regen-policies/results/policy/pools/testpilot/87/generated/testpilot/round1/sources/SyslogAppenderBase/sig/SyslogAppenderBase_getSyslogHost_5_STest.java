package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#getSyslogHost()}.
 */
public class SyslogAppenderBase_getSyslogHost_5_STest {

    @Test
    public void testGetSyslogHost() {
        // Create a mock of the abstract class that calls real methods for non‑abstract members.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = (SyslogAppenderBase<Object>)
                Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. Verify the default value (as defined in CoreConstants).
        String defaultHost = appender.getSyslogHost();
        assertThat("Default syslog host should be the constant defined in CoreConstants",
                defaultHost, Matchers.equalTo(CoreConstants.SYSLOG_HOST));

        // 2. Set a custom host and verify the getter returns the new value.
        String customHost = "my.custom.host";
        appender.setSyslogHost(customHost);
        assertEquals("Getter should return the host that was set via the setter", customHost,
                appender.getSyslogHost());
    }
}
