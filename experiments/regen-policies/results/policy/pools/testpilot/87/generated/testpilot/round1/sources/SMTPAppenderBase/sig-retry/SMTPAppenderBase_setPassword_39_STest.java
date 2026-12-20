package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setPassword_39_STest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} that exposes the
     * protected {@code password} field via a public getter. This allows us to
     * verify that {@code setPassword(String)} correctly stores the supplied
     * value.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // No‑op implementations for the abstract members – they are not used
        // in this test.

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        public CyclicBufferTracker<Object> getCyclicBufferTracker() {
            return null;
        }

        // The abstract method required by SMTPAppenderBase.
        @Override
        public Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }

        // Expose the protected password field for verification.
        public String getPassword() {
            return this.password;
        }

        // The abstract start/stop methods from AppenderBase are already
        // implemented in the superclass; no further overrides are required.
    }

    @Test
    public void testSetPassword() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify that a normal (non‑null) password is stored correctly.
        String secret = "s3cr3tP@ssw0rd";
        appender.setPassword(secret);
        assertEquals("Password should be stored exactly as supplied", secret, appender.getPassword());

        // Verify that setting the password to null clears the field.
        appender.setPassword(null);
        assertNull("Password should be null after setting null", appender.getPassword());
    }
}
