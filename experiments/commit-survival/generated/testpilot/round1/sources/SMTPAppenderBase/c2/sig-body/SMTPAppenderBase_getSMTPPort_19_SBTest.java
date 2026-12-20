package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPPort_19_SBTest {

    @Test
    public void testGetSMTPPort() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing purposes
            }
        };

        // Verify the default SMTP port (Logback defaults to 25)
        int defaultPort = appender.getSMTPPort();
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Change the SMTP port using the public setter and verify the getter reflects the change
        int customPort = 587;
        appender.setSMTPPort(customPort);
        assertEquals("SMTP port should reflect the value set via setSMTPPort()", customPort, appender.getSMTPPort());
    }
}
