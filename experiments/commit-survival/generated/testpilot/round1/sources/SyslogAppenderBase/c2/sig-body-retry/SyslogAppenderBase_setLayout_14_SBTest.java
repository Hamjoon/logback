package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the behaviour of {@link SyslogAppenderBase#setLayout(Layout)}.
 * The method should not allow a layout to be set directly and must issue a warning.
 */
public class SyslogAppenderBase_setLayout_14_SBTest {

    /**
     * A minimal concrete implementation of {@link SyslogAppenderBase} that captures
     * the warning message emitted by {@code setLayout}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        private String warnedMessage;

        @Override
        protected void append(String eventObject) {
            // No‑op – not needed for this test.
        }

        /**
         * {@link SyslogAppenderBase} requires subclasses to provide a severity for each event.
         * For the purpose of this test the value is irrelevant, so we simply return 0.
         */
        @Override
        protected int getSeverityForEvent(String eventObject) {
            return 0;
        }

        @Override
        public void addWarn(String msg) {
            // Capture the warning for verification and then delegate to the super implementation.
            this.warnedMessage = msg;
            super.addWarn(msg);
        }

        public String getWarnedMessage() {
            return warnedMessage;
        }
    }

    @Test
    public void testSetLayout() {
        // Arrange: create the test appender and a mock layout.
        TestSyslogAppender appender = new TestSyslogAppender();
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);

        // Act: attempt to set the layout.
        appender.setLayout(mockLayout);

        // Assert: a warning should have been recorded.
        String warning = appender.getWarnedMessage();
        assertNotNull("Expected a warning message when setting a layout on SyslogAppenderBase", warning);
        assertThat(warning, Matchers.containsString("The layout of a SyslogAppender cannot be set directly"));
    }
}
