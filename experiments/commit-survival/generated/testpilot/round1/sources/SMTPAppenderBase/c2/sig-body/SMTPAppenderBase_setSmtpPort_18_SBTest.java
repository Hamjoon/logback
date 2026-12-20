package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#setSmtpPort(int)}.
 */
public class SMTPAppenderBase_setSmtpPort_18_SBTest {

    @Test
    public void testSetSmtpPort() {
        // Create a real‑method mock of the abstract class so that concrete methods
        // (like setSmtpPort / getSmtpPort) are executed while abstract methods are
        // left as no‑ops.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Verify the default port (Logback defaults to 25) – this is optional but
        // gives us a baseline.
        int defaultPort = appender.getSmtpPort();
        assertTrue("Default SMTP port should be positive", defaultPort > 0);

        // Set a custom port and verify that the setter correctly updates the field.
        int customPort = 587;
        appender.setSmtpPort(customPort);
        assertEquals("SMTP port should be updated by setSmtpPort()", customPort, appender.getSmtpPort());
    }
}
