package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SyslogAppenderBase#append(Object)}.
 */
public class SyslogAppenderBase_append_2_STest {

    /**
     * Concrete subclass of {@link SyslogAppenderBase} that captures the message
     * passed to {@code sendMessage} instead of sending it over the network.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        private String capturedMessage;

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
        protected void sendMessage(String msg) {
            // Capture the message instead of performing I/O.
            this.capturedMessage = msg;
        }

        /**
         * SyslogAppenderBase requires a severity for each event. For the purpose
         * of this test we can return any valid syslog severity (e.g. 6 = INFO).
         */
        @Override
        protected int getSeverityForEvent(String event) {
            return 6; // INFO severity
        }

        public String getCapturedMessage() {
            return capturedMessage;
        }
    }

    @Test
    public void testAppend() {
        // Arrange: create appender and a mocked layout.
        TestSyslogAppender appender = new TestSyslogAppender();
        @SuppressWarnings("unchecked")
        Layout<String> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.doLayout("test-event")).thenReturn("formatted-message");

        appender.setLayout(layout);
        // start() must be called because SyslogAppenderBase#append checks isStarted().
        appender.start();

        // Act: invoke the protected append method via the public wrapper in the test subclass.
        appender.append("test-event");

        // Assert: the message produced by the layout is what was captured.
        assertEquals("formatted-message", appender.getCapturedMessage());

        // Verify that the layout was invoked exactly once with the correct event.
        Mockito.verify(layout, Mockito.times(1)).doLayout("test-event");
    }
}
