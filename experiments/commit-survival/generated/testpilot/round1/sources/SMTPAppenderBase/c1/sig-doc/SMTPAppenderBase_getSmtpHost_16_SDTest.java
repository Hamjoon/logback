package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpHost_16_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            // A very simple Layout implementation – the content is irrelevant for this test.
            return new Layout<Object>() {
                @Override
                public String doLayout(Object event) {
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

                @Override
                public String getContentType() {
                    return "text/plain";
                }
            };
        }
    }

    @Test
    public void testGetSmtpHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the SMTP host should be null (no value has been configured yet)
        assertNull("SMTP host should be null before it is set", appender.getSmtpHost());

        // Set a specific host and verify that the getter returns the same value
        String expectedHost = "smtp.test.example.com";
        appender.setSmtpHost(expectedHost);
        assertEquals("SMTP host getter should return the value set via the setter",
                expectedHost, appender.getSmtpHost());
    }
}
