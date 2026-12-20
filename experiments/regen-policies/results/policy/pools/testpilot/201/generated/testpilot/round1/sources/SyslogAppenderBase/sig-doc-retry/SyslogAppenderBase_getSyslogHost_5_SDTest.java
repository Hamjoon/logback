package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSyslogHost_5_SDTest {

    @Test
    public void testGetSyslogHost() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            // The current Logback API declares getFacility() as public
            @Override
            public int getFacility() {
                // Dummy facility value; not relevant for this test
                return 0;
            }

            // Newer Logback versions renamed the severity method to
            // getSeverityForEvent(Object). Implement it here.
            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Dummy severity; not relevant for this test
                return 0;
            }

            // getMessageSuffix() is no longer abstract in recent versions,
            // but we provide a trivial implementation for completeness.
            @Override
            protected String getMessageSuffix() {
                return "";
            }
        };

        // Verify the default syslog host (Logback defaults to "localhost")
        assertEquals("localhost", appender.getSyslogHost());

        // Change the syslog host and verify the getter reflects the new value
        String customHost = "192.168.1.100";
        appender.setSyslogHost(customHost);
        assertEquals(customHost, appender.getSyslogHost());
    }
}
