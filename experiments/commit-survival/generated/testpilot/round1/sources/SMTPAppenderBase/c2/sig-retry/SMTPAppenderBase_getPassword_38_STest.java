package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getPassword_38_STest {

    /**
     * Minimal concrete implementation of the abstract {@link SMTPAppenderBase}
     * so that we can instantiate it and exercise {@code getPassword()}.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeSubjectLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test – returning null is acceptable for the
            // password‑related functionality we are exercising.
            return null;
        }
    }

    @Test
    public void testGetPassword() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // By default the password should be null
        assertNull("Password should be null before it is set", appender.getPassword());

        // After setting a non‑null value, getPassword must return the same value
        String secret = "s3cr3tP@ssw0rd";
        appender.setPassword(secret);
        assertEquals("Password returned does not match the value that was set", secret, appender.getPassword());

        // Setting an empty string is a valid operation and should be returned unchanged
        appender.setPassword("");
        assertEquals("Password should be the empty string after being set to \"\"", "", appender.getPassword());

        // Setting it back to null should again yield null
        appender.setPassword(null);
        assertNull("Password should be null after being set to null", appender.getPassword());
    }
}
