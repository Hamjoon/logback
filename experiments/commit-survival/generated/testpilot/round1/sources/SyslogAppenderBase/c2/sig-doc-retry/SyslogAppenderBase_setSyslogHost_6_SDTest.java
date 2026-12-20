package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setSyslogHost(String)}.
 */
public class SyslogAppenderBase_setSyslogHost_6_SDTest {

    @Test
    public void testSetSyslogHost() throws Exception {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override public void start() {}
            @Override public void stop() {}

            // SyslogAppenderBase has an abstract method that must be implemented.
            // For the purpose of this test we can return any valid severity value.
            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // 6 corresponds to INFO severity in Syslog
                return 6;
            }
        };

        // The host we want to set
        String expectedHost = "syslog.example.com";

        // Invoke the method under test
        appender.setSyslogHost(expectedHost);

        // Use reflection to read the private field that stores the host
        Field syslogHostField = SyslogAppenderBase.class.getDeclaredField("syslogHost");
        syslogHostField.setAccessible(true);
        String actualHost = (String) syslogHostField.get(appender);

        // Verify that the field was correctly updated
        assertEquals("The syslogHost field should contain the value passed to setSyslogHost",
                     expectedHost, actualHost);
    }
}
