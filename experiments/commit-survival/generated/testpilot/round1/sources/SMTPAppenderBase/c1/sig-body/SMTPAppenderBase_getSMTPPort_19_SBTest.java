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
                // No‑op – we only need the instance for testing the getter/setter
            }
        };

        // Capture the default port (Logback defaults to 25)
        int defaultPort = appender.getSMTPPort();

        // Verify that the default is not the custom value we will set later
        assertNotEquals("Default port should differ from the test value", 587, defaultPort);

        // Set a custom SMTP port and verify the getter returns it
        appender.setSMTPPort(587);
        assertEquals("Getter should return the port set via setter", 587, appender.getSMTPPort());
    }
}
