package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setLocalhost_22_SBDTest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // Simple stub implementation sufficient for the test
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            layout.start();
            return layout;
        }
    }

    @Test
    public void testSetLocalhost() {
        // Preserve any existing system property so we can restore it later
        final String originalProperty = System.getProperty("mail.smtp.localhost");

        try {
            TestSMTPAppender appender = new TestSMTPAppender();

            // Verify initial state is null
            assertNull("Initial localhost should be null", appender.getLocalhost());
            assertNull("Initial system property should be null",
                    System.getProperty("mail.smtp.localhost"));

            // Set a new localhost value
            String newHost = "my.test.host";
            appender.setLocalhost(newHost);

            // The getter should return the value we set
            assertEquals("Getter should return the value set via setLocalhost",
                    newHost, appender.getLocalhost());

            // The corresponding system property must be updated
            assertEquals("System property mail.smtp.localhost must be set",
                    newHost, System.getProperty("mail.smtp.localhost"));
        } finally {
            // Restore the original system property to avoid side‑effects for other tests
            if (originalProperty != null) {
                System.setProperty("mail.smtp.localhost", originalProperty);
            } else {
                System.clearProperty("mail.smtp.localhost");
            }
        }
    }
}
