package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SMTPAppenderBase#getSmtpPort()}.
 */
public class SMTPAppenderBase_getSmtpPort_20_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and let the real constructor initialise the default fields
     * (e.g. {@code smtpPort = 25}).
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }
    }

    @Test
    public void testGetSmtpPort() {
        // Use a real instance (not a mock) so that the constructor runs and
        // initialises the default SMTP port to 25.
        SMTPAppenderBase<Object> appender = new TestSMTPAppender();

        // Verify the default value (the implementation defines 25 as the default).
        int defaultPort = appender.getSmtpPort();
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Change the port and verify that the getter returns the new value.
        int newPort = 2525;
        appender.setSmtpPort(newPort);
        assertEquals("Getter should return the value set via setter", newPort, appender.getSmtpPort());
    }
}
