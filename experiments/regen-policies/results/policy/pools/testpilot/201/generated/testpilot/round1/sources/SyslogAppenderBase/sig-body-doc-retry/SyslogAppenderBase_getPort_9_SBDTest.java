package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_SBDTest {

    @Test
    public void testGetPort() {
        // Create a concrete instance of the abstract SyslogAppenderBase using an anonymous class.
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we only need the getPort / setPort behavior for this test.
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity; the actual value is irrelevant for this test.
                return 0;
            }
        };

        // Verify the default port (Logback's default is 514).
        assertEquals("Default port should be 514", 514, appender.getPort());

        // Change the port and verify that getPort reflects the new value.
        int newPort = 12345;
        appender.setPort(newPort);
        assertEquals("Port should be updated to the value set via setPort()", newPort, appender.getPort());
    }
}
