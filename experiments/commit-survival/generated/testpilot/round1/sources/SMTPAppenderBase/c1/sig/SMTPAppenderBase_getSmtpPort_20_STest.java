package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getSmtpPort()}.
 */
public class SMTPAppenderBase_getSmtpPort_20_STest {

    @Test
    public void testGetSmtpPort() {
        // Create a real‑method mock of the abstract class so that we can call the concrete
        // getSmtpPort()/setSmtpPort(int) methods without needing a full concrete subclass.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // By default the SMTP port should be the standard value (25).
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port and verify that the getter reflects the new value.
        int newPort = 587;
        appender.setSmtpPort(newPort);
        assertEquals("SMTP port should reflect the value set via setSmtpPort", newPort, appender.getSmtpPort());
    }
}
