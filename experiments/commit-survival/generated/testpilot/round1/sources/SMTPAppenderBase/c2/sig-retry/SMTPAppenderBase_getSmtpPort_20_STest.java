package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpPort_20_STest {

    @Test
    public void testGetSmtpPort() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing purposes
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // The test does not need a real PatternLayout, so we can safely return null.
                return null;
            }
        };

        // Verify the default SMTP port (Logback defaults to 25)
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port using the public setter and verify the getter reflects the change
        int customPort = 587;
        appender.setSmtpPort(customPort);
        assertEquals("SMTP port should reflect the value set via setSmtpPort()", customPort, appender.getSmtpPort());
    }
}
