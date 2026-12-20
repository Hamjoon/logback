package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setMaxMessageSize_12_SDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} that
     * captures the message that would be sent over the network.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        String capturedMessage;

        @Override
        protected void sendMessage(String message) {
            // Instead of sending the message, just store it for verification.
            this.capturedMessage = message;
        }

        @Override
        protected int getSeverityForEvent(Object event) {
            // Use INFO severity (6) for testing purposes.
            return 6;
        }
    }

    @Test
    public void testSetMaxMessageSize() {
        // Create the test appender and a trivial layout that returns the event's toString().
        TestSyslogAppender appender = new TestSyslogAppender();
        Layout<Object> layout = new Layout<Object>() {
            @Override
            public String doLayout(Object event) {
                return event.toString();
            }

            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return null; }
        };
        appender.setLayout(layout);

        // Set a small maximum message size to force truncation.
        appender.setMaxMessageSize(10);
        appender.start();

        // A message longer than the configured maximum.
        String longMessage = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        appender.doAppend(longMessage);

        // Verify that the message was truncated to the configured size.
        assertNotNull("The appender should have captured a message", appender.capturedMessage);
        assertEquals("The captured message should be truncated to the max size",
                     10, appender.capturedMessage.length());
        assertEquals("The captured message should contain the first 10 characters of the original",
                     longMessage.substring(0, 10), appender.capturedMessage);
    }
}
