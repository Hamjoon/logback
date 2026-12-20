package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code append(E)} method of {@link SyslogAppenderBase}.
 */
public class SyslogAppenderBase_append_2_STest {

    /**
     * Verifies that {@code append(E)} uses the configured {@link Layout} to format the
     * event and then forwards the formatted message to {@code sendMessage(String)}.
     */
    @Test
    public void testAppend() {
        // Arrange ------------------------------------------------------------
        // a dummy event object
        Object event = new Object();

        // a mock Layout that returns a known string
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout(event)).thenReturn("formatted-message");

        // a concrete SyslogAppenderBase that captures the message sent to sendMessage
        class TestAppender extends SyslogAppenderBase<Object> {
            String capturedMessage = null;

            @Override
            protected void sendMessage(String msg) {
                this.capturedMessage = msg;
            }

            // Required abstract method implementation
            @Override
            protected int getSeverityForEvent(Object event) {
                // Return a default severity (e.g., INFO = 6) – the exact value is irrelevant for this test
                return 6;
            }
        }

        TestAppender appender = new TestAppender();
        appender.setLayout(mockLayout);
        appender.start(); // required before doAppend

        // Act ----------------------------------------------------------------
        appender.doAppend(event); // triggers protected append(E)

        // Assert -------------------------------------------------------------
        // verify that the layout was invoked
        Mockito.verify(mockLayout).doLayout(event);

        // verify that the formatted message was passed to sendMessage
        assertEquals("formatted-message", appender.capturedMessage);
    }
}
