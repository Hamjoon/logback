package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SMTPAppenderBase#getSmtpPort()}.
 */
public class SMTPAppenderBase_getSmtpPort_20_STest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate the class and test its concrete behaviour (the default SMTP
     * port and the setter/getter).
     */
    private static class MinimalSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to actually log anything.
        }
    }

    @Test
    public void testGetSmtpPort() {
        // Use a real instance (via the minimal concrete subclass) so that field
        // initialisers are executed. This gives us the default port defined by
        // SMTPAppenderBase (which is 25).
        SMTPAppenderBase<Object> appender = new MinimalSMTPAppender();

        // By default Logback uses port 25 for SMTP.
        int defaultPort = appender.getSmtpPort();
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Change the port and verify the getter reflects the new value.
        int newPort = 587;
        appender.setSmtpPort(newPort);
        assertEquals("SMTP port should reflect the value set via setSmtpPort()", newPort, appender.getSmtpPort());
    }
}
