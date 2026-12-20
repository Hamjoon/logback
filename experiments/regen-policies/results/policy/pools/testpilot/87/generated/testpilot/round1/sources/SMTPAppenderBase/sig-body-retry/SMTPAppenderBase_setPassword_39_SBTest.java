package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setPassword_39_SBTest {

    @Test
    public void testSetPassword() throws Exception {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op for testing
            }

            // The abstract methods required by SMTPAppenderBase
            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Not needed for this test – return null
                return null;
            }

            @Override
            protected PatternLayout makeNewFromPatternLayout(String pattern) {
                // Not needed for this test – return null
                return null;
            }
        };

        // Access the private 'password' field via reflection
        Field passwordField = SMTPAppenderBase.class.getDeclaredField("password");
        passwordField.setAccessible(true);

        // Verify that a non‑null password is stored correctly
        String secret = "s3cr3tP@ssw0rd";
        appender.setPassword(secret);
        assertEquals("Password should be set to the provided value", secret, passwordField.get(appender));

        // Verify that setting the password to null clears the field
        appender.setPassword(null);
        assertNull("Password should be null after setting null", passwordField.get(appender));
    }
}
