package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setMaxMessageSize_12_SBDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise the {@code setMaxMessageSize} method.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override public String getFacility() { return null; }
        @Override public String getSyslogHost() { return null; }
        @Override public int getPort() { return 0; }
        @Override public String getSuffixPattern() { return null; }
        @Override public Layout<Object> getLayout() { return null; }
    }

    @Test
    public void testSetMaxMessageSize() {
        // Arrange: create a fresh appender instance
        TestSyslogAppender appender = new TestSyslogAppender();

        // The default maxMessageSize should be the constant defined by CoreConstants
        assertEquals("Default maxMessageSize should match CoreConstants",
                CoreConstants.DEFAULT_MAX_MESSAGE_SIZE, appender.maxMessageSize);

        // Act: change the maxMessageSize
        int newSize = 12_345;
        appender.setMaxMessageSize(newSize);

        // Assert: the internal field reflects the new value
        assertEquals("maxMessageSize should be updated by setMaxMessageSize",
                newSize, appender.maxMessageSize);
    }
}
