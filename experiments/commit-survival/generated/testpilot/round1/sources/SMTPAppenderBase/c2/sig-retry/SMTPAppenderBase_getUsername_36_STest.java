package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getUsername_36_STest {

    // Minimal concrete subclass to allow instantiation of the abstract SMTPAppenderBase
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void fillBuffer(Object event) {
            // no‑op for testing
        }

        @Override
        protected String makeSubject(Object event) {
            return null; // not needed for this test
        }

        @Override
        protected void sendBuffer() {
            // no‑op for testing
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // not needed for this test – return null
            return null;
        }
    }

    @Test
    public void testGetUsername() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // By default the username should be null
        assertNull("Username should be null before it is set", appender.getUsername());

        // Set a username and verify that getUsername returns the same value
        String expected = "testUser";
        appender.setUsername(expected);
        assertEquals("getUsername should return the value set via setUsername", expected, appender.getUsername());

        // Reset to null and verify again
        appender.setUsername(null);
        assertNull("Username should be null after being reset to null", appender.getUsername());
    }
}
