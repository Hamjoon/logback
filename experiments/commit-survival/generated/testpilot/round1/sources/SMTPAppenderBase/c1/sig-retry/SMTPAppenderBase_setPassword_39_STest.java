package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setPassword_39_STest {

    /**
     * Minimal concrete implementation of the abstract {@link SMTPAppenderBase}
     * that provides stub implementations for all abstract members.
     */
    private static class MinimalSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return "test-subject";
        }

        @Override
        public String getFrom() {
            return "from@example.com";
        }

        @Override
        public String getTo() {
            return "to@example.com";
        }

        @Override
        public String getSMTPHost() {
            return "localhost";
        }

        @Override
        public int getSMTPPort() {
            return 25;
        }

        @Override
        public String getSMTPProtocol() {
            return "smtp";
        }

        @Override
        public String getSMTPUsername() {
            return null;
        }

        @Override
        public String getSMTPPassword() {
            return null;
        }

        /**
         * The base class requires a {@code PatternLayout} for the "To" field.
         * For the purpose of this test the layout is not used, so we simply
         * return {@code null}.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            return null;
        }

        // The abstract {@link AppenderBase} requires an implementation of
        // {@code append}, but it is never invoked in this test.
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }
    }

    @Test
    public void testSetPassword() throws Exception {
        // Create the concrete appender instance
        SMTPAppenderBase<Object> appender = new MinimalSMTPAppender();

        // Use reflection to access the private 'password' field
        Field passwordField = SMTPAppenderBase.class.getDeclaredField("password");
        passwordField.setAccessible(true);

        // First, set a non‑null password and verify the field is updated
        String secret = "s3cr3tP@ss";
        appender.setPassword(secret);
        assertEquals("Password should be set to the provided value", secret, passwordField.get(appender));

        // Then, set the password to null and verify the field becomes null
        appender.setPassword(null);
        assertNull("Password should be null after setting null", passwordField.get(appender));
    }
}
