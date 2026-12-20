package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.AppenderBase;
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
     *
     * This implementation works with plain {@link String} events, avoiding any
     * dependency on Logback‑classic classes.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        private String capturedMessage;

        /** Capture the message instead of sending it over the network. */
        @Override
        protected void send(String message) {
            this.capturedMessage = message;
        }

        /** Return the captured message for assertions. */
        String getCapturedMessage() {
            return capturedMessage;
        }

        /* --------------------------------------------------------------------- */
        /*  The following abstract methods are required by SyslogAppenderBase. */
        /*  They are declared {@code public} in the base class, therefore we must */
        /*  keep the same (or broader) visibility here.                           */
        /* --------------------------------------------------------------------- */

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

        @Override
        public String getStackTracePattern() {
            return "";
        }

        @Override
        protected int getSeverityForEvent(Object event) {
            // Use a generic INFO severity (6) – the exact value is irrelevant for this test.
            return 6;
        }

        @Override
        public Layout<String> getLayout() {
            // Simple layout that returns the raw string (the event itself).
            return new Layout<String>() {
                @Override
                public String doLayout(String event) {
                    return event;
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

        // Append the event – this will invoke the overridden send method.
        appender.append(longMessage);

        // Retrieve the captured message and verify truncation.
        String sent = appender.getCapturedMessage();
        assertNotNull("Message should have been captured", sent);
        // The sent message must not exceed the configured max size.
        assertThat(sent.length(), Matchers.lessThanOrEqualTo(100));
        // It must be a prefix of the original (i.e., truncated, not altered otherwise).
        assertTrue("Sent message should be a prefix of the original", longMessage.startsWith(sent));
    }
}
