package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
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

        // AppenderBase already provides a default Layout handling; we can return null here
        @Override
        public Layout<Object> getLayout() {
            return null;
        }
    }

    @Test
    public void testGetMaxMessageSize() {
        TestAppender appender = new TestAppender();

        // Verify the default maxMessageSize matches the constant defined by Logback
        int defaultSize = appender.getMaxMessageSize();
        assertEquals(CoreConstants.DEFAULT_MAX_MESSAGE_SIZE, defaultSize);

        // Change the maxMessageSize and verify the getter reflects the new value
        int customSize = 1234;
        appender.setMaxMessageSize(customSize);
        assertEquals(customSize, appender.getMaxMessageSize());
    }
}
