package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPPort_17_SBDTest {

    @Test
    public void testSetSMTPPort() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubject(Object eventObject) {
                // Simple stub implementation – not used in this test
                return "test-subject";
            }
        };

        // Verify the default SMTP port (Logback defaults to 25)
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Use the alias method setSMTPPort(int) and verify the change
        appender.setSMTPPort(587);
        assertEquals("SMTP port should be updated to 587", 587, appender.getSmtpPort());

        // Test another value, including a boundary case (0)
        appender.setSMTPPort(0);
        assertEquals("SMTP port should be updated to 0", 0, appender.getSmtpPort());
    }
}
