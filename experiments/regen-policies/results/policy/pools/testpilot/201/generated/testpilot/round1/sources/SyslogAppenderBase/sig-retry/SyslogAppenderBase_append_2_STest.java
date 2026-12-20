package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code append(E)} method of {@link SyslogAppenderBase}.
 * The test verifies that:
 * <ul>
 *   <li>When the appender is not started, no message is sent.</li>
 *   <li>When the appender is started, the layout is invoked and the resulting
 *       string is passed to {@code sendMessage}.</li>
 * </ul>
 */
public class SyslogAppenderBase_append_2_STest {

    /**
     * Concrete implementation of {@link SyslogAppenderBase} that captures the
     * message sent via {@code sendMessage}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {
        String sentMessage = null;

        @Override
        protected void sendMessage(String message) {
            // Capture the message for assertions.
            this.sentMessage = message;
        }

        /**
         * Minimal implementation required by {@link SyslogAppenderBase}.
         * For the purpose of this test the severity is irrelevant, so we
         * simply return the INFO severity (6).
         */
        @Override
        protected int getSeverityForEvent(String event) {
            return 6; // INFO severity
        }
    }

    @Test
    public void testAppend() {
        // Arrange – create a mock layout that returns a known string.
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout(Mockito.anyString())).thenReturn("formatted-message");

        // Create the concrete appender and inject the mock layout.
        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setLayout(mockLayout);

        // -----------------------------------------------------------------
        // 1. Verify that when the appender is NOT started, append does nothing.
        // -----------------------------------------------------------------
        appender.append("event-before-start");
        assertNull("No message should be sent before the appender is started", appender.sentMessage);
        // The layout must not have been invoked.
        Mockito.verify(mockLayout, Mockito.never()).doLayout(Mockito.anyString());

        // -----------------------------------------------------------------
        // 2. Start the appender and invoke append – now the layout should be used
        //    and the formatted string should be sent.
        // -----------------------------------------------------------------
        appender.start();                     // marks the appender as started
        appender.append("event-after-start");

        // The layout should have been called exactly once with the event object.
        Mockito.verify(mockLayout, Mockito.times(1)).doLayout("event-after-start");

        // The captured message must match the layout's return value.
        assertEquals("The message sent by sendMessage must be the formatted layout output",
                     "formatted-message", appender.sentMessage);
    }
}
