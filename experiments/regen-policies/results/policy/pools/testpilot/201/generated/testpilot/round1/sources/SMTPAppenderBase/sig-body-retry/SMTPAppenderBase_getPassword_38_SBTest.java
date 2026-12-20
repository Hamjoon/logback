package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.pattern.PatternLayoutBase;

/**
 * Fixed test for {@link SMTPAppenderBase#getPassword()}.
 * The abstract {@code SMTPAppenderBase} requires an implementation of the
 * {@code makeNewToPatternLayout(String)} method, which is provided here with a
 * minimal stub returning {@code null} because the test does not depend on the
 * layout functionality.
 */
public class SMTPAppenderBase_getPassword_38_SBTest {

    @Test
    public void testGetPassword() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
                // The test does not need a real layout, so we return null.
                return null;
            }
        };

        // By default the password should be null
        assertNull("Password should be null before it is set", appender.getPassword());

        // Set a password and verify that getPassword returns the same value
        String expectedPassword = "mySecretPassword";
        appender.setPassword(expectedPassword);
        assertEquals("getPassword should return the value set via setPassword",
                     expectedPassword, appender.getPassword());
    }
}
