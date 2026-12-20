package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPPort_19_STest {

    @Test
    public void testGetSMTPPort() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubject(Object event) {
                // Simple implementation sufficient for the test
                return "test-subject";
            }
        };

        // Verify the default SMTP port (Logback's default is 25)
        assertEquals("Default SMTP port should be 25", 25, appender.getSMTPPort());

        // Change the port using the public setter and verify the getter reflects the change
        int customPort = 587;
        appender.setSMTPPort(customPort);
        assertEquals("SMTP port should reflect the value set via setSMTPPort()", customPort, appender.getSMTPPort());
    }
}
