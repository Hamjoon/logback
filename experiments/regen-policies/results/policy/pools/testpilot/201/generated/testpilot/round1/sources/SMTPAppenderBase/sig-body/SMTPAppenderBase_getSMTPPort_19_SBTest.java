package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPPort_19_SBTest {

    @Test
    public void testGetSMTPPort() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op – we only need the object to be instantiated
            }
        };

        // Verify the default port (Logback defaults to 25, but we only assert that the getter works)
        int defaultPort = appender.getSMTPPort();
        assertTrue("Default SMTP port should be a positive integer", defaultPort > 0);

        // Change the SMTP port using the public setter
        int customPort = 587;
        appender.setSMTPPort(customPort);

        // The getter should now return the value we set
        assertEquals("getSMTPPort() should return the value set via setSMTPPort()", 
                     customPort, appender.getSMTPPort());
    }
}
