package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getUsername_36_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link SMTPAppenderBase}
     * so that we can instantiate it in the test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes
        }
    }

    @Test
    public void testGetUsername() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the username should be null
        assertNull("Username should be null before it is set", appender.getUsername());

        // Set a username and verify that the getter returns the same value
        String expectedUsername = "user@example.com";
        appender.setUsername(expectedUsername);
        assertEquals("Getter should return the username that was set", expectedUsername, appender.getUsername());
    }
}
