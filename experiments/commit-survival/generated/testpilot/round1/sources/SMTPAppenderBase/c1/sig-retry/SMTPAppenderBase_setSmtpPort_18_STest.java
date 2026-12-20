package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and use the public {@code getSmtpPort()} / {@code setSmtpPort()}
     * methods.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // Simple layout implementation sufficient for the test.
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            return layout;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing actual logging behaviour here.
        }

        @Override
        public void start() {
            // No‑op: start logic is irrelevant for this test.
        }

        @Override
        public void stop() {
            // No‑op: stop logic is irrelevant for this test.
        }
    }

    @Test
    public void testSetSmtpPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default port (Logback defaults to 25)
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port to a typical alternative (e.g., 587 for TLS)
        int newPort = 587;
        appender.setSmtpPort(newPort);

        // The internal field must reflect the new value
        assertEquals("SMTP port should be updated by setSmtpPort()", newPort, appender.getSmtpPort());
    }
}
