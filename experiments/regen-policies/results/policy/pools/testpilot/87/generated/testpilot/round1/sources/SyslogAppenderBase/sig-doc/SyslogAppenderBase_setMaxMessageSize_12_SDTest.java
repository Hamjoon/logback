package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.classic.Level;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SyslogAppenderBase#setMaxMessageSize(int)}.
 */
public class SyslogAppenderBase_setMaxMessageSize_12_SDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} that captures
     * the message sent to the (abstract) {@code send(String)} method.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<LoggingEvent> {

        private String capturedMessage;

        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 514;
        }

        @Override
        protected String getFacility() {
            return "LOCAL0";
        }

        @Override
        protected String getSuffixPattern() {
            return "";
        }

        @Override
        protected String getStackTracePattern() {
            return "";
        }

        @Override
        public Layout<LoggingEvent> getLayout() {
            // Simple layout that returns the raw message.
            return new Layout<LoggingEvent>() {
                @Override
                public String doLayout(LoggingEvent event) {
                    return event.getFormattedMessage();
                }

                @Override
                public String getFileHeader() {
                    return null;
                }

                @Override
                public String getPresentationHeader() {
                    return null;
                }

                @Override
                public String getPresentationFooter() {
                    return null;
                }

                @Override
                public String getFileFooter() {
                    return null;
                }

                @Override
                public void start() {
                }

                @Override
                public void stop() {
                }

                @Override
                public boolean isStarted() {
                    return true;
                }
            };
        }

        @Override
        protected void send(String message) {
            // Capture the message instead of sending it over the network.
            this.capturedMessage = message;
        }

        String getCapturedMessage() {
            return capturedMessage;
        }
    }

    @Test
    public void testSetMaxMessageSize() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // Verify the default size (as defined in SyslogAppenderBase).
        assertEquals(65400, appender.getMaxMessageSize());

        // Change the max size and verify the setter works.
        appender.setMaxMessageSize(100);
        assertEquals(100, appender.getMaxMessageSize());

        // Build a message longer than the new limit.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 150; i++) {
            sb.append('A');
        }
        String longMessage = sb.toString();

        // Create a LoggingEvent with that message.
        LoggingEvent event = new LoggingEvent();
        event.setLoggerName("test");
        event.setLevel(Level.INFO);
        event.setMessage(longMessage);
        event.setThreadName(Thread.currentThread().getName());
        event.setTimeStamp(System.currentTimeMillis());

        // Append the event – this will invoke the overridden send method.
        appender.append(event);

        // Retrieve the captured message and verify truncation.
        String sent = appender.getCapturedMessage();
        assertNotNull("Message should have been captured", sent);
        // The sent message must not exceed the configured max size.
        assertThat(sent.length(), Matchers.lessThanOrEqualTo(100));
        // It must be a prefix of the original (i.e., truncated, not altered otherwise).
        assertTrue("Sent message should be a prefix of the original", longMessage.startsWith(sent));
    }
}
