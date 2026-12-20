package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SMTPAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPHost_13_STest {

    @Test
    public void testSetSMTPHost() {
        // Use the concrete subclass provided by logback‑classic
        SMTPAppender appender = new SMTPAppender();

        // Normal, non‑null value
        String host = "smtp.example.org";
        appender.setSMTPHost(host);
        assertEquals("SMTP host should be stored correctly", host, appender.getSMTPHost());

        // Setting the host to null should clear the stored value
        appender.setSMTPHost(null);
        assertNull("SMTP host should be null after setting null", appender.getSMTPHost());
    }
}
