package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_SDTest {

    @Test
    public void testSetSmtpPort() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing purposes
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Not needed for this test – return null
                return null;
            }
        };

        // Verify the default SMTP port (as defined in the source) is 25
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port to a typical alternative (e.g., 587) and verify
        int newPort = 587;
        appender.setSmtpPort(newPort);
        assertEquals("SMTP port should be updated to the value set via setSmtpPort()", newPort, appender.getSmtpPort());

        // Also test setting the port to a non‑standard positive value
        int anotherPort = 2525;
        appender.setSmtpPort(anotherPort);
        assertEquals("SMTP port should reflect the most recent set value", anotherPort, appender.getSmtpPort());
    }
}
