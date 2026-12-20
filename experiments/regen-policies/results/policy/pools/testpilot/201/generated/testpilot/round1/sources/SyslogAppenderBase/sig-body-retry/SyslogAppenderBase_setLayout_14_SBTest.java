package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SyslogAppenderBase_setLayout_14_SBTest {

    /**
     * A concrete subclass of {@link SyslogAppenderBase} that captures the warning
     * message emitted by {@code setLayout(Layout)}.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {
        String warnedMessage;

        @Override
        public void addWarn(String msg) {
            // Capture the warning for the test instead of delegating to the real
            // StatusManager (which would require a fully‑initialised Context).
            this.warnedMessage = msg;
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // The concrete implementation is irrelevant for this test; return a
            // default severity value.
            return 0;
        }
    }

    @Test
    public void testSetLayout() {
        // Arrange: create the test appender and a dummy layout.
        TestAppender appender = new TestAppender();
        @SuppressWarnings("unchecked")
        Layout<Object> dummyLayout = Mockito.mock(Layout.class);

        // Act: attempt to set the layout.
        appender.setLayout(dummyLayout);

        // Assert: a warning should have been recorded.
        assertNotNull("Expected a warning message to be recorded", appender.warnedMessage);
        String expectedPrefix = "The layout of a SyslogAppender cannot be set directly.";
        assertTrue("Warning should start with the expected prefix",
                appender.warnedMessage.startsWith(expectedPrefix));
        assertTrue("Warning should contain the URL defined in SyslogAppenderBase",
                appender.warnedMessage.contains(SyslogAppenderBase.SYSLOG_LAYOUT_URL));

        // The layout should remain unchanged (null) because the method refuses to set it.
        assertNull("Layout must remain null after calling setLayout", appender.getLayout());
    }
}
