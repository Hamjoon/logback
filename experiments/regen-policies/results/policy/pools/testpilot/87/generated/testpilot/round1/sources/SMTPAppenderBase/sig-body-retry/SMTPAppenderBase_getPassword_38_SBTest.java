package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getPassword_38_SBTest {

    @Test
    public void testGetPassword() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            public void start() {
                // No‑op for testing
            }

            @Override
            public void stop() {
                // No‑op for testing
            }

            // The abstract method that must be implemented; returning null is sufficient for this test
            @Override
            protected ch.qos.logback.core.LayoutBase<Object> makeNewToPatternLayout(String pattern) {
                return null;
            }
        };

        // By default the password should be null
        assertNull("Password should be null before it is set", appender.getPassword());

        // Set a password and verify that the getter returns the same value
        String expectedPassword = "s3cr3tP@ssw0rd";
        appender.setPassword(expectedPassword);
        assertEquals("Getter should return the password that was set", expectedPassword, appender.getPassword());
    }
}
