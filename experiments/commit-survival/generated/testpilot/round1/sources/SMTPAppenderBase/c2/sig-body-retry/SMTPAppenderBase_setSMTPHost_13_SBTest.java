package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPHost_13_SBTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and verify the effect of {@code setSMTPHost(String)}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // Expose the SMTP host via the public getter provided by SMTPAppenderBase.
        public String getSmtpHost() {
            return this.getSMTPHost();
        }

        // -----------------------------------------------------------------
        // Required abstract method implementations – they return dummy values
        // sufficient for the test; the actual sending logic is never exercised.
        // -----------------------------------------------------------------
        @Override
        public String getSubject() {
            return "Test Subject";
        }

        @Override
        public String getFrom() {
            return "from@example.com";
        }

        @Override
        public String getTo() {
            return "to@example.com";
        }

        @Override
        public String getCc() {
            return null;
        }

        @Override
        public String getBcc() {
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            // Very simple layout that just returns the object's toString().
            return new Layout<Object>() {
                @Override
                public String doLayout(Object event) {
                    return event == null ? "" : event.toString();
                }

                @Override
                public String getContentType() {
                    return "text/plain";
                }

                @Override
                public String getFileHeader() {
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
        public EventEvaluator<Object> getEvaluator() {
            // No evaluation needed for this test.
            return null;
        }

        // -----------------------------------------------------------------
        // Additional abstract members introduced in newer Logback versions.
        // -----------------------------------------------------------------
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test – returning null is acceptable.
            return null;
        }

        // The abstract start/stop methods from AppenderBase are already concrete,
        // but we override them to keep the test lightweight.
        @Override
        public void start() {
            // No-op – we don't need any real start‑up logic.
        }

        @Override
        public void stop() {
            // No-op.
        }
    }

    @Test
    public void testSetSMTPHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        String expectedHost = "smtp.example.com";
        appender.setSMTPHost(expectedHost);

        assertEquals("SMTP host should be set by setSMTPHost()", expectedHost, appender.getSmtpHost());
    }
}
