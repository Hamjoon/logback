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
 * Tests for {@link SyslogAppenderBase#setSyslogHost(String)}.
 */
public class SyslogAppenderBase_setSyslogHost_6_STest {

    @Test
    public void testSetSyslogHost() {
        // Create a real‑method mock of the abstract class so that we can invoke the concrete
        // setSyslogHost/getSyslogHost methods while all abstract methods are stubbed.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = (SyslogAppenderBase<Object>) Mockito.mock(
                SyslogAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Initially the host should be null.
        assertNull("Initial syslogHost should be null", appender.getSyslogHost());

        // Set a non‑null host and verify the getter returns the same value.
        String host = "logback.example.com";
        appender.setSyslogHost(host);
        assertEquals("syslogHost should be set to the provided value", host, appender.getSyslogHost());

        // Setting the host to null should clear the field.
        appender.setSyslogHost(null);
        assertNull("syslogHost should be null after setting null", appender.getSyslogHost());
    }
}
