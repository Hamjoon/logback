package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPPort_17_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSMTPPort} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the configuration behaviour.
        }
    }

    @Test
    public void testSetSMTPPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default SMTP port (as defined in the source: 25)
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port using the alias method setSMTPPort(int)
        int newPort = 587;
        appender.setSMTPPort(newPort);

        // The getter should now reflect the new value
        assertEquals("SMTP port should be updated by setSMTPPort", newPort, appender.getSmtpPort());
    }
}
