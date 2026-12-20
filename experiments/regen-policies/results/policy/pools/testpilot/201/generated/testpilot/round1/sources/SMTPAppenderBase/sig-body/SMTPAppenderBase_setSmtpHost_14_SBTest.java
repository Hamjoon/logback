package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpHost_14_SBTest {

    @Test
    public void testSetSmtpHost() throws Exception {
        // Create a mock that calls real methods for concrete implementations.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Access the protected smtpHost field via reflection.
        Field smtpHostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        smtpHostField.setAccessible(true);

        // Initially the field should be null.
        assertNull("smtpHost should be null before any call", smtpHostField.get(appender));

        // Set a non‑null host and verify the field is updated.
        String host = "smtp.example.com";
        appender.setSmtpHost(host);
        assertEquals("smtpHost should be set to the provided value", host, smtpHostField.get(appender));

        // Set the host to null and verify the field is cleared.
        appender.setSmtpHost(null);
        assertNull("smtpHost should be null after setting null", smtpHostField.get(appender));
    }
}
