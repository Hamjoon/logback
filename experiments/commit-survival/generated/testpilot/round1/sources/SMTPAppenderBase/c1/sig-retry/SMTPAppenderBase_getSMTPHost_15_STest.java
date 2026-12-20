package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getSMTPHost()}.
 */
public class SMTPAppenderBase_getSMTPHost_15_STest {

    @Test
    public void testGetSMTPHost() {
        // Create a real‑method mock of the abstract class *using* the real constructor
        // so that the default field initialisation (smtpHost = "localhost") is performed.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.withSettings()
                       .useConstructor()
                       .defaultAnswer(Mockito.CALLS_REAL_METHODS));

        // By default the host should be the Logback default ("localhost").
        assertEquals("localhost", appender.getSMTPHost());

        // Set a custom host and verify that the getter returns the new value.
        String customHost = "mail.example.com";
        appender.setSMTPHost(customHost);
        assertEquals(customHost, appender.getSMTPHost());
    }
}
