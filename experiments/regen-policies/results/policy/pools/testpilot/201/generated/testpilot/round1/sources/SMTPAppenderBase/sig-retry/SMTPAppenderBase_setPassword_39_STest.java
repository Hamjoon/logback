package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setPassword_39_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that
     * exposes the protected {@code password} field via a public getter.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String getSubject(Object event) {
            // Not needed for this test
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            // Not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test
            return null;
        }

        /** Expose the protected password field for verification. */
        public String getPassword() {
            return this.password;
        }
    }

    @Test
    public void testSetPassword() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify that a non‑null password is stored unchanged.
        String secret = "s3cr3tP@ssw0rd";
        appender.setPassword(secret);
        assertEquals("Password should be stored exactly as supplied", secret, appender.getPassword());

        // Verify that setting a null password clears the field.
        appender.setPassword(null);
        assertNull("Password should be null after setting null", appender.getPassword());
    }
}
