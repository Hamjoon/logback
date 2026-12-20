package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SMTPAppender;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpHost_14_SBTest {

    @Test
    public void testSetSmtpHost() {
        // Create a concrete SMTPAppender (which extends SMTPAppenderBase)
        SMTPAppender appender = new SMTPAppender();

        // Verify the default value is null (as defined in the base class)
        assertNull("Default smtpHost should be null", appender.getSmtpHost());

        // Set a new SMTP host
        String expectedHost = "mail.example.com";
        appender.setSmtpHost(expectedHost);

        // Verify that the host was stored correctly
        assertEquals("smtpHost should be set to the value provided", expectedHost, appender.getSmtpHost());

        // Change the host to another value and verify again
        String anotherHost = "smtp.another.org";
        appender.setSmtpHost(anotherHost);
        assertEquals("smtpHost should reflect the most recent value set", anotherHost, appender.getSmtpHost());

        // Setting the host to null should reset the field to null
        appender.setSmtpHost(null);
        assertNull("smtpHost should be null after setting null", appender.getSmtpHost());
    }
}
