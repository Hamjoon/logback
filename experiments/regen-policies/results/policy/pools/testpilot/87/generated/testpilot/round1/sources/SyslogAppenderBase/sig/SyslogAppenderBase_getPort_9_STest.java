package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getPort_9_STest {

    // Minimal concrete implementation of the abstract SyslogAppenderBase
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected Layout<Object> buildLayout() {
            // For this test the layout is irrelevant, so we return null.
            return null;
        }
    }

    @Test
    public void testGetPort() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // Verify the default port (as defined by SyslogAppenderBase)
        assertEquals(SyslogAppenderBase.DEFAULT_PORT, appender.getPort());

        // Change the port and verify that the getter reflects the new value
        int customPort = 12345;
        appender.setPort(customPort);
        assertEquals(customPort, appender.getPort());
    }
}
