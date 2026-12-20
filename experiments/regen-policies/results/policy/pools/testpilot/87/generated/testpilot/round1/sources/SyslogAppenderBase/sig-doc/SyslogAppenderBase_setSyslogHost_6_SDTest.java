package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setSyslogHost(String)}.
 */
public class SyslogAppenderBase_setSyslogHost_6_SDTest {

    @Test
    public void testSetSyslogHost() throws Exception {
        // Create a partial mock that calls real methods (SyslogAppenderBase is abstract)
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. Normal host name
        String host = "syslog.example.org";
        appender.setSyslogHost(host);

        Field syslogHostField = SyslogAppenderBase.class.getDeclaredField("syslogHost");
        syslogHostField.setAccessible(true);
        Object value = syslogHostField.get(appender);
        assertEquals("The syslogHost field should contain the value passed to setSyslogHost", host, value);

        // 2. Null value – the field should be set to null without throwing
        appender.setSyslogHost(null);
        value = syslogHostField.get(appender);
        assertNull("The syslogHost field should be null after setting a null host", value);
    }
}
