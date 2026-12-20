package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpHost_16_SBTest {

    @Test
    public void testGetSmtpHost() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase.
        // The abstract method makeNewToPatternLayout(String) is overridden with a
        // dummy implementation because it is not needed for this test.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected ch.qos.logback.core.Layout<Object> makeNewToPatternLayout(String pattern) {
                // The layout is irrelevant for the get/set smtpHost test,
                // so we simply return null.
                return null;
            }
        };

        // Verify the default value is null
        assertNull("smtpHost should be null before it is set", appender.getSmtpHost());

        // Set a host and verify the getter returns the same value
        String expectedHost = "mail.example.com";
        appender.setSmtpHost(expectedHost);
        assertEquals("smtpHost getter should return the value set via setter",
                     expectedHost, appender.getSmtpHost());
    }
}
