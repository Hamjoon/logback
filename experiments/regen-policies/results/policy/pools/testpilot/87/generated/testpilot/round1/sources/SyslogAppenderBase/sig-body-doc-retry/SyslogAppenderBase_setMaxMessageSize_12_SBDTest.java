package ch.qos.logback.core.net;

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

        // SyslogAppenderBase has this abstract method; a simple stub is sufficient for the test.
        @Override
        protected int getSeverityForEvent(Object eventObject) {
            return 0;
        }
    }

    @Test
    public void testSetMaxMessageSize() {
        // Arrange: create a fresh appender instance
        TestSyslogAppender appender = new TestSyslogAppender();

        // The default maxMessageSize should be a positive value (the exact constant
        // may differ between Logback versions, so we only assert it is > 0).
        assertTrue("Default maxMessageSize should be positive", appender.maxMessageSize > 0);

        // Act: change the maxMessageSize
        int newSize = 12_345;
        appender.setMaxMessageSize(newSize);

        // Assert: the internal field reflects the new value
        assertEquals("maxMessageSize should be updated by setMaxMessageSize",
                newSize, appender.maxMessageSize);
    }
}
