package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpPort_20_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code getSmtpPort()} / {@code setSmtpPort(int)}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String getSubject(Object event) {
            // Simple stub implementation – the subject is irrelevant for this test.
            return "test-subject";
        }

        /**
         * The abstract {@code makeNewToPatternLayout} method must be implemented.
         * For the purpose of this test we can return a very simple {@link Layout}
         * implementation that does nothing.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    // No actual formatting needed for the test.
                    return null;
                }
            };
        }
    }

    @Test
    public void testGetSmtpPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // The default SMTP port defined by Logback is 25.
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port and verify the getter reflects the new value.
        int customPort = 587;
        appender.setSmtpPort(customPort);
        assertEquals("SMTP port should reflect the value set via setSmtpPort", customPort, appender.getSmtpPort());
    }
}
