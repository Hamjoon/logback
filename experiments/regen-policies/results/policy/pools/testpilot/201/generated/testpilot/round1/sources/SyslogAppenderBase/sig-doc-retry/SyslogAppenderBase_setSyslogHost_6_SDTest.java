package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setSyslogHost_6_SDTest {

    @Test
    public void testSetSyslogHost() throws Exception {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity; the actual value is irrelevant for this test
                return 0;
            }
        };

        // 1. Set a normal host name and verify the private field is updated
        String host = "example.com";
        appender.setSyslogHost(host);

        java.lang.reflect.Field syslogHostField = SyslogAppenderBase.class.getDeclaredField("syslogHost");
        syslogHostField.setAccessible(true);
        Object storedValue = syslogHostField.get(appender);
        assertEquals("The syslogHost field should contain the value passed to setSyslogHost()", host, storedValue);

        // 2. Set the host to null and verify the field becomes null
        appender.setSyslogHost(null);
        assertNull("The syslogHost field should be null after setting a null value", syslogHostField.get(appender));
    }
}
