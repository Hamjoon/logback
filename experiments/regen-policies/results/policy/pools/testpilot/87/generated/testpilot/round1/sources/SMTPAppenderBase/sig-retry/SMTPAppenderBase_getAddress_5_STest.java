package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.mail.internet.InternetAddress;

/**
 * Tests for {@link SMTPAppenderBase#getAddress(String)}.
 */
public class SMTPAppenderBase_getAddress_5_STest {

    /**
     * Simple concrete subclass exposing the protected {@code getAddress} method.
     */
    private static class TestableSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String getSubject(Object event) {
            return "subject";
        }

        @Override
        protected String getBody(Object event) {
            return "body";
        }

        /**
         * The {@code SMTPAppenderBase} class has an abstract method
         * {@code makeNewToPatternLayout(String)} that must be implemented.
         * For the purpose of this test we can safely return {@code null}
         * because the method is never invoked.
         */
        @Override
        protected ch.qos.logback.core.LayoutBase<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }

        /** Public wrapper so the protected method can be invoked from the test. */
        public InternetAddress publicGetAddress(String address) {
            return getAddress(address);
        }
    }

    @Test
    public void testGetAddress() {
        TestableSMTPAppender appender = new TestableSMTPAppender();

        // 1. Valid address should be parsed correctly.
        InternetAddress valid = appender.publicGetAddress("test@example.com");
        assertNotNull("Valid address should not be null", valid);
        assertEquals("test@example.com", valid.getAddress());

        // 2. Null input should yield null without throwing.
        InternetAddress nullResult = appender.publicGetAddress(null);
        assertNull("Null input should return null", nullResult);

        // 3. Invalid address should be handled gracefully and return null.
        InternetAddress invalid = appender.publicGetAddress("invalid@@example.com");
        assertNull("Invalid address should return null", invalid);
    }
}
