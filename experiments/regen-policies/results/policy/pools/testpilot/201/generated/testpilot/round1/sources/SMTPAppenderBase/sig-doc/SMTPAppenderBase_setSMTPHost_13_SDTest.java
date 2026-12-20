package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SMTPAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPHost_13_SDTest {

    @Test
    public void testSetSMTPHost() {
        // Create a concrete SMTPAppender (which extends SMTPAppenderBase)
        SMTPAppender appender = new SMTPAppender();

        // Initially the host should be null
        assertNull("SMTP host should be null before being set", appender.getSMTPHost());

        // Set a valid host and verify the getter returns the same value
        String host = "smtp.example.com";
        appender.setSMTPHost(host);
        assertEquals("SMTP host should be set to the provided value", host, appender.getSMTPHost());

        // Setting the host to null should clear the value
        appender.setSMTPHost(null);
        assertNull("SMTP host should be null after being cleared", appender.getSMTPHost());
    }
}
