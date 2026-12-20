package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpHost_16_SBDTest {

    @Test
    public void testGetSmtpHost() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op – we only need the getter/setter behaviour
            }

            // The abstract method that must be implemented for the class to be concrete.
            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // The test does not depend on the actual layout, so a simple stub is sufficient.
                return null;
            }
        };

        // 1. Verify the default value is null
        assertNull("Default smtpHost should be null", appender.getSmtpHost());

        // 2. Set a host name and verify the getter returns the same value
        String expectedHost = "smtp.example.com";
        appender.setSmtpHost(expectedHost);
        assertEquals("Getter should return the value set via setSmtpHost()", expectedHost, appender.getSmtpHost());
    }
}
