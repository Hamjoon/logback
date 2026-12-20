package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpPort_20_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code getSmtpPort()}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes.
        }
    }

    @Test
    public void testGetSmtpPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default SMTP port (Logback defaults to 25).
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port and verify the getter reflects the new value.
        int newPort = 587;
        appender.setSmtpPort(newPort);
        assertEquals("SMTP port should reflect the value set via setSmtpPort", newPort, appender.getSmtpPort());
    }
}
