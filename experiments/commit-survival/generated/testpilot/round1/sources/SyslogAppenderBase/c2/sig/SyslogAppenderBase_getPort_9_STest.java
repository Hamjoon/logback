package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_STest {

    // Minimal concrete subclass of SyslogAppenderBase to allow instantiation.
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes.
        }
    }

    @Test
    public void testGetPort() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // Verify the default port supplied by SyslogAppenderBase.
        assertEquals(SyslogAppenderBase.DEFAULT_PORT, appender.getPort());

        // Change the port and verify the getter reflects the new value.
        int newPort = 12345;
        appender.setPort(newPort);
        assertEquals(newPort, appender.getPort());
    }
}
