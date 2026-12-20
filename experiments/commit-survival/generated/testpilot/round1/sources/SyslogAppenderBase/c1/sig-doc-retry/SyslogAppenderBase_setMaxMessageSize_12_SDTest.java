package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#setMaxMessageSize(int)}.
 */
public class SyslogAppenderBase_setMaxMessageSize_12_SDTest {

    /**
     * Verifies that the max‑message size set via {@code setMaxMessageSize}
     * is honoured – messages longer than the configured size are truncated.
     */
    @Test
    public void testSetMaxMessageSize() {
        // -----------------------------------------------------------------
        // Arrange – a concrete SyslogAppenderBase that captures the sent message
        // -----------------------------------------------------------------
        class TestSyslogAppender extends SyslogAppenderBase<String> {
            String capturedMessage;

            @Override
            protected void sendMessage(String message) {
                this.capturedMessage = message;
            }

            // SyslogAppenderBase requires a severity for the event; for the test
            // any constant value is sufficient.
            @Override
            protected int getSeverityForEvent(String event) {
                return 0; // INFO‑like severity
            }
        }

        TestSyslogAppender appender = new TestSyslogAppender();

        // Mock a Layout that simply returns the event (the raw string) unchanged
        @SuppressWarnings("unchecked")
        Layout<String> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.doLayout(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Configure the appender
        appender.setLayout(layout);
        appender.setRemoteHost("localhost");
        appender.setPort(514);
        appender.setFacility("LOCAL0");
        appender.setSuffixPattern("");
        appender.setMaxMessageSize(10); // very small size to force truncation
        appender.start();

        // -----------------------------------------------------------------
        // Act – log a message longer than the configured max size
        // -----------------------------------------------------------------
        String longMessage = "123456789012345"; // 15 characters
        appender.doAppend(longMessage);

        // -----------------------------------------------------------------
        // Assert – the captured message is truncated to exactly 10 characters
        // -----------------------------------------------------------------
        assertNotNull("The appender should have captured a message", appender.capturedMessage);
        assertEquals("Message should be truncated to the configured max size",
                     10, appender.capturedMessage.length());
        assertEquals("Message content should be the first 10 characters of the original",
                     "1234567890", appender.capturedMessage);
    }
}
