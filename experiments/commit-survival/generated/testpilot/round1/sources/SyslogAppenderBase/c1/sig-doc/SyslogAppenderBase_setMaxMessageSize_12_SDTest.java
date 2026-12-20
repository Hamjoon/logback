package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.Level;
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
        class TestSyslogAppender extends SyslogAppenderBase<ILoggingEvent> {
            String capturedMessage;

            @Override
            protected void sendMessage(String message) {
                this.capturedMessage = message;
            }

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
                return "";
            }
        }

        TestSyslogAppender appender = new TestSyslogAppender();

        // Mock a Layout that simply returns the event's formatted message
        @SuppressWarnings("unchecked")
        Layout<ILoggingEvent> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.doLayout(Mockito.any()))
               .thenAnswer(invocation -> {
                   ILoggingEvent ev = invocation.getArgument(0);
                   return ev.getFormattedMessage();
               });

        // Configure the appender
        appender.setLayout(layout);
        appender.setMaxMessageSize(10); // very small size to force truncation
        appender.start();

        // -----------------------------------------------------------------
        // Act – log a message longer than the configured max size
        // -----------------------------------------------------------------
        LoggerContext ctx = new LoggerContext();
        Logger logger = ctx.getLogger("testLogger");
        LoggingEvent event = new LoggingEvent(
                "dummy.FQCN",          // fqcn of the logger class
                logger,
                Level.INFO,
                "123456789012345",     // 15 characters
                null,
                null);

        appender.doAppend(event);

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
