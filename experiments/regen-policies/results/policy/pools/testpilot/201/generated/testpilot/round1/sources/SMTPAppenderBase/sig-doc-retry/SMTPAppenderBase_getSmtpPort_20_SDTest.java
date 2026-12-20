package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SMTPAppenderBase#getSmtpPort()}.
 */
public class SMTPAppenderBase_getSmtpPort_20_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code getSmtpPort}/{@code setSmtpPort}
     * methods.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // The original abstract methods (or concrete ones we simply override)
        // are provided here.  No @Override annotation is used because the
        // signatures may have changed between Logback versions.

        protected Layout<Object> makeSubjectLayout() {
            // Not needed for this test – return a dummy layout.
            return null;
        }

        protected Layout<Object> makeBodyLayout() {
            // Not needed for this test – return a dummy layout.
            return null;
        }

        // New abstract method introduced in recent Logback versions.
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setContext(context);          // 'context' is protected in AppenderBase
            layout.setPattern(pattern);
            layout.start();
            return layout;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not used in this test
        }
    }

    @Test
    public void testGetSmtpPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default SMTP port (as defined in SMTPAppenderBase) is 25
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port and verify the getter reflects the new value
        int newPort = 587;
        appender.setSmtpPort(newPort);
        assertEquals("SMTP port should reflect the value set via setSmtpPort", newPort, appender.getSmtpPort());
    }
}
