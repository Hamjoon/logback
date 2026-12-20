package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_SBTest {

    @Test
    public void testGetPort() {
        // Create a concrete instance of the abstract SyslogAppenderBase using an anonymous subclass
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }

            @Override
            protected Severity getSeverityForEvent(Object eventObject) {
                // Return a default severity for the test; INFO is a reasonable choice
                return Severity.INFO;
            }
        };

        // Verify the default port (Logback's SyslogAppenderBase defaults to 514)
        int defaultPort = appender.getPort();
        assertEquals("Default port should be 514", 514, defaultPort);

        // Change the port using the protected setter (exposed via reflection for the test)
        int newPort = 12345;
        try {
            java.lang.reflect.Method setPortMethod = SyslogAppenderBase.class.getDeclaredMethod("setPort", int.class);
            setPortMethod.setAccessible(true);
            setPortMethod.invoke(appender, newPort);
        } catch (Exception e) {
            fail("Failed to set port via reflection: " + e.getMessage());
        }

        // Verify that getPort returns the newly set value
        assertEquals("Port should reflect the value set via setPort", newPort, appender.getPort());
    }
}
