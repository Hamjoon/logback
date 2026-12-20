package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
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
            // Very simple Layout – the content is irrelevant for this test.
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

                @Override
                public String getFileHeader() {
                    return null;
                }

                @Override
                public String getFileFooter() {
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
            };
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            // Body layout is not used in this test; a simple stub is sufficient.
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

                @Override
                public String getFileHeader() {
                    return null;
                }

                @Override
                public String getFileFooter() {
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
            };
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
            // Use the concrete PatternLayout implementation provided by Logback.
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            return layout;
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
