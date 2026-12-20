package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPHost_15_STest {

    @Test
    public void testGetSMTPHost() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            public String getSubject() {
                return "test-subject";
            }

            @Override
            public String getBody() {
                return "test-body";
            }
        };

        // Verify the default SMTP host (as defined by Logback) is "localhost"
        assertEquals("localhost", appender.getSMTPHost());

        // Change the SMTP host using the public setter and verify the getter reflects the change
        String customHost = "mail.example.com";
        appender.setSMTPHost(customHost);
        assertEquals(customHost, appender.getSMTPHost());
    }
}
