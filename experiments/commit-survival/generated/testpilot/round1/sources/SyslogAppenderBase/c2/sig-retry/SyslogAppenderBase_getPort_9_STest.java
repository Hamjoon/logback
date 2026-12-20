package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_STest {

    // Minimal concrete subclass of SyslogAppenderBase to allow instantiation.
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a dummy severity (e.g., LOG_EMERG = 0) for the test.
            return 0;
        }
    }

    @Test
    public void testGetPort() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // Verify the default port supplied by SyslogAppenderBase.
        // The default port is defined as 514 in SyslogAppenderBase.
        int expectedDefaultPort = 514;
        assertEquals(expectedDefaultPort, appender.getPort());

        // Change the port and verify the getter reflects the new value.
        int newPort = 12345;
        appender.setPort(newPort);
        assertEquals(newPort, appender.getPort());
    }
}
