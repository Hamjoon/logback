package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPPort_19_SDTest {

    @Test
    public void testGetSMTPPort() {
        // Create a concrete instance of SMTPAppenderBase (it is not abstract in logback-core)
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            // No additional behaviour required for this test
        };

        // Verify the default SMTP port (logback defaults to 25)
        int defaultPort = appender.getSMTPPort();
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Change the port using the public setter and verify the getter reflects the change
        int newPort = 587;
        appender.setSMTPPort(newPort);
        assertEquals("SMTP port should reflect the value set via setSMTPPort()", newPort, appender.getSMTPPort());

        // Additional sanity check: setting to zero (allowed by the API) should be returned correctly
        appender.setSMTPPort(0);
        assertEquals("SMTP port should be 0 after setting it explicitly", 0, appender.getSMTPPort());
    }
}
