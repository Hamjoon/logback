package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getMaxMessageSize_11_SBTest {

    // Minimal concrete subclass of the abstract SyslogAppenderBase
    private static class TestAppender extends SyslogAppenderBase<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        @Override
        public String getFacility() {
            return "LOCAL0";
        }

        @Override
        public String getSuffixPattern() {
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        // SyslogAppenderBase requires a severity for each event; we simply return INFO (6)
        @Override
        protected int getSeverityForEvent(Object eventObject) {
            return 6; // INFO severity as defined by RFC 3164
        }
    }

    @Test
    public void testGetMaxMessageSize() {
        TestAppender appender = new TestAppender();

        // Verify the default maxMessageSize matches the value used by Logback (1 MiB)
        int defaultSize = appender.getMaxMessageSize();
        assertEquals(1024 * 1024, defaultSize);

        // Change the maxMessageSize and verify the getter reflects the new value
        int customSize = 1234;
        appender.setMaxMessageSize(customSize);
        assertEquals(customSize, appender.getMaxMessageSize());
    }
}
