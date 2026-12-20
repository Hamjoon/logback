package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getSmtpHost()}.
 */
public class SMTPAppenderBase_getSmtpHost_16_SBDTest {

    @Test
    public void testGetSmtpHost() {
        // Create a mock that calls real methods for the concrete parts of SMTPAppenderBase
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the smtpHost should be null
        assertNull("smtpHost should be null before it is set", appender.getSmtpHost());

        // Set a host name and verify that the getter returns the same value
        String expectedHost = "mail.example.com";
        appender.setSmtpHost(expectedHost);
        assertEquals("smtpHost getter should return the value set via setter", expectedHost, appender.getSmtpHost());
    }
}
