package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getSmtpPort()}.
 */
public class SMTPAppenderBase_getSmtpPort_20_SBDTest {

    @Test
    public void testGetSmtpPort() {
        // Create a real‑method mock of the abstract class so that concrete methods
        // (including getSmtpPort / setSmtpPort) behave as in the real implementation.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Verify the default value (the implementation defines 25 as the default).
        int defaultPort = appender.getSmtpPort();
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Change the port and verify that the getter returns the new value.
        int newPort = 2525;
        appender.setSmtpPort(newPort);
        assertEquals("Getter should return the value set via setter", newPort, appender.getSmtpPort());
    }
}
