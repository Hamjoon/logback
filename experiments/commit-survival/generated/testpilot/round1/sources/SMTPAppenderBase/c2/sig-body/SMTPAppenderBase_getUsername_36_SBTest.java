package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getUsername_36_SBTest {

    /**
     * Concrete implementation of the abstract {@link SMTPAppenderBase} so that we can
     * instantiate it and test the {@code getUsername()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing purposes.
        }
    }

    @Test
    public void testGetUsername() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the username should be {@code null}
        assertNull("Username should be null before it is set", appender.getUsername());

        // Set a username and verify that the getter returns the same value
        String expectedUsername = "alice";
        appender.setUsername(expectedUsername);
        assertEquals("Getter should return the username that was set", expectedUsername, appender.getUsername());
    }
}
