package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setPort_10_STest {

    // Minimal concrete implementation of the abstract SyslogAppenderBase
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the object to be instantiable for the test
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (INFO) – the actual value is irrelevant for this test
            return LOG_INFO;
        }
    }

    @Test
    public void testSetPort() {
        DummySyslogAppender appender = new DummySyslogAppender();

        // Verify the default port (Logback uses 514 as the default)
        int defaultPort = appender.getPort();
        assertEquals(514, defaultPort);

        // Change the port and verify that the setter updates the internal state
        int newPort = 12345;
        appender.setPort(newPort);
        assertEquals(newPort, appender.getPort());
    }
}
