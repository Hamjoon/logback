package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpHost_16_SBTest {

    @Test
    public void testGetSmtpHost() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // Verify the default value is null
        assertNull("smtpHost should be null before it is set", appender.getSmtpHost());

        // Set a host and verify the getter returns the same value
        String expectedHost = "mail.example.com";
        appender.setSmtpHost(expectedHost);
        assertEquals("smtpHost getter should return the value set via setter", expectedHost, appender.getSmtpHost());
    }
}
