package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSyslogHost_5_SDTest {

    @Test
    public void testGetSyslogHost() {
        // Create a concrete instance of the abstract SyslogAppenderBase using an anonymous class
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }

            @Override
            public void start() {
                // No-op for testing
            }

            @Override
            public void stop() {
                // No-op for testing
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a default severity for testing purposes
                return 0;
            }
        };

        // By default the syslogHost should be null
        assertNull("Syslog host should be null before it is set", appender.getSyslogHost());

        // Set a syslog host and verify the getter returns the same value
        String expectedHost = "localhost";
        appender.setSyslogHost(expectedHost);
        assertEquals("Syslog host getter should return the value set via setter",
                     expectedHost, appender.getSyslogHost());

        // Change the host to another value and verify again
        String anotherHost = "192.168.1.100";
        appender.setSyslogHost(anotherHost);
        assertEquals("Syslog host getter should reflect the most recent value set",
                     anotherHost, appender.getSyslogHost());
    }
}
