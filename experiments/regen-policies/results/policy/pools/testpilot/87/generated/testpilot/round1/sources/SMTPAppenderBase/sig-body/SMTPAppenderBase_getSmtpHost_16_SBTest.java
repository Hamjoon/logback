package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getSmtpHost()}.
 *
 * The test verifies the default value (null) and that the value set via
 * {@link SMTPAppenderBase#setSmtpHost(String)} is returned unchanged.
 */
public class SMTPAppenderBase_getSmtpHost_16_SBTest {

    @Test
    public void testGetSmtpHost() {
        // Create a real‑method mock of the abstract class.  CALLS_REAL_METHODS makes
        // all concrete methods (including the getter/setter) behave as in the real class,
        // while abstract methods are left as no‑ops.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the smtpHost field should be null.
        assertNull("smtpHost should be null before it is set", appender.getSmtpHost());

        // Set a host name and verify that the getter returns the same value.
        String expectedHost = "mail.example.com";
        appender.setSmtpHost(expectedHost);
        assertEquals("smtpHost getter should return the value set via setter", expectedHost, appender.getSmtpHost());
    }
}
