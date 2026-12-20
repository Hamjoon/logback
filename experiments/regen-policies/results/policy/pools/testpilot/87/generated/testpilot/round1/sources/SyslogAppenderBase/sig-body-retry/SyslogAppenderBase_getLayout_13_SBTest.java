package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code getLayout()} method of {@link SyslogAppenderBase}.
 */
public class SyslogAppenderBase_getLayout_13_SBTest {

    @Test
    public void testGetLayout() {
        // Arrange: create a mock Layout and a concrete SyslogAppenderBase instance
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        TestSyslogAppender appender = new TestSyslogAppender();

        // Act: inject the mock layout via the protected field and retrieve it
        appender.setLayout(mockLayout);
        Layout<String> returnedLayout = appender.getLayout();

        // Assert: the returned layout should be the same instance that was set
        assertSame("getLayout() should return the layout that was set", mockLayout, returnedLayout);
    }

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} required for testing.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        // Provide a public setter for the protected {@code layout} field so the test can inject a mock.
        @Override
        public void setLayout(Layout<String> layout) {
            this.layout = layout;
        }

        // The following abstract methods are required by SyslogAppenderBase.
        // For the purpose of this test they can return simple constant values.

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
            return "USER";
        }

        @Override
        protected int getSeverityForEvent(Object event) {
            // Return a default severity (e.g., INFO = 6) – the exact value is irrelevant for this test.
            return 6;
        }
    }
}
