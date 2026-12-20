package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import ch.qos.logback.core.Layout;

public class SMTPAppenderBase_getSMTPPort_19_SBDTest {

    @Test
    public void testGetSMTPPort() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Not needed for this test – return a dummy value
                return null;
            }
        };

        // 1. Verify the default SMTP port (Logback defaults to 25)
        assertEquals("Default SMTP port should be 25", 25, appender.getSMTPPort());

        // 2. Change the port via the public setter and verify the getter reflects the change
        int customPort = 587;
        appender.setSMTPPort(customPort);
        assertEquals("SMTP port should reflect the value set via setSMTPPort", customPort, appender.getSMTPPort());

        // 3. Ensure the alias method getSMTPPort() returns the same value as getSmtpPort()
        assertEquals("Alias method getSMTPPort() must return the same value as getSmtpPort()",
                appender.getSmtpPort(), appender.getSMTPPort());
    }
}
