package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SMTPAppenderBase#getSmtpPort()}.
 */
public class SMTPAppenderBase_getSmtpPort_20_SDTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code getSmtpPort()} method.
     */
    private static class MinimalSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String makeSubject(Object eventObject) {
            // Not relevant for this test.
            return "subject";
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for the port test.
        }

        /**
         * Required abstract method from {@link SMTPAppenderBase}. The implementation
         * creates a simple {@link PatternLayout} that is never used in this test,
         * but satisfies the contract.
         */
        @Override
        protected PatternLayout<Object> makeNewToPatternLayout(String pattern) {
            PatternLayout<Object> layout = new PatternLayout<>();
            layout.setPattern(pattern);
            // Ensure the layout has a context; otherwise start() may fail.
            layout.setContext(getContext());
            layout.start();
            return layout;
        }
    }

    @Test
    public void testGetSmtpPort() {
        // Create the concrete appender.
        MinimalSMTPAppender appender = new MinimalSMTPAppender();

        // By default Logback uses port 25 for SMTP.
        int defaultPort = appender.getSmtpPort();
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Change the port using the public setter and verify the getter reflects it.
        int newPort = 587;
        appender.setSmtpPort(newPort);
        assertEquals("SMTP port should reflect the value set via setSmtpPort()", newPort, appender.getSmtpPort());
    }
}
