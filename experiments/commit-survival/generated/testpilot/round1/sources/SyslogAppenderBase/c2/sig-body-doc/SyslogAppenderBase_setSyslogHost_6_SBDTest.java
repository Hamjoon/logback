package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SyslogAppenderBase_setSyslogHost_6_SBDTest {

    @Test
    public void testSetSyslogHost() throws Exception {
        // Create a real‑method mock of the abstract SyslogAppenderBase.
        SyslogAppenderBase<?> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify that a non‑null host is stored correctly.
        String host = "syslog.example.com";
        appender.setSyslogHost(host);
        Field syslogHostField = SyslogAppenderBase.class.getDeclaredField("syslogHost");
        syslogHostField.setAccessible(true);
        assertEquals("The syslogHost field should contain the value set via setSyslogHost",
                host, syslogHostField.get(appender));

        // Verify that setting the host to null clears the field.
        appender.setSyslogHost(null);
        assertNull("The syslogHost field should be null after setting a null value",
                syslogHostField.get(appender));
    }
}
