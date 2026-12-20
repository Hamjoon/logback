package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SMTPAppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpPort_20_SBDTest {

    @Test
    public void testGetSmtpPort() {
        // Create a concrete instance of the abstract SMTPAppenderBase via an anonymous subclass
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            // The abstract method that SMTPAppenderBase requires.
            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // For the purpose of this test we do not need a real layout,
                // so returning null is sufficient.
                return null;
            }
        };

        // Verify the default SMTP port (Logback defaults to 25)
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port using the setter and verify the getter reflects the change
        appender.setSmtpPort(587);
        assertEquals("SMTP port should reflect the value set via setSmtpPort", 587, appender.getSmtpPort());
    }
}
