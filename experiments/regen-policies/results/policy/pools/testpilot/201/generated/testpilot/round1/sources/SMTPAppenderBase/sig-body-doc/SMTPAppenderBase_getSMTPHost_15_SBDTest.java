package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPHost_15_SBDTest {

    @Test
    public void testGetSMTPHost() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // 1. By default the SMTP host should be null
        assertNull("SMTP host should be null before it is set", appender.getSMTPHost());

        // 2. Setting the host via setSMTPHost should be reflected by getSMTPHost
        String host1 = "smtp.example.com";
        appender.setSMTPHost(host1);
        assertEquals("getSMTPHost should return the value set via setSMTPHost", host1, appender.getSMTPHost());

        // 3. Setting the host via the legacy setSmtpHost should also be reflected
        String host2 = "mail2.example.com";
        appender.setSmtpHost(host2);
        assertEquals("getSMTPHost should return the value set via setSmtpHost", host2, appender.getSMTPHost());
    }
}
