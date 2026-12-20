package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_SBDTest {

    @Test
    public void testGetPort() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            public void start() {
                // No‑op for testing
            }

            @Override
            public void stop() {
                // No‑op for testing
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity; not used in this test
                return 0;
            }
        };

        // Verify the default port (Logback uses 514 as the default)
        assertEquals(SyslogAppenderBase.DEFAULT_PORT, appender.getPort());

        // Change the port and verify that getPort reflects the new value
        int customPort = 1514;
        appender.setPort(customPort);
        assertEquals(customPort, appender.getPort());
    }
}
