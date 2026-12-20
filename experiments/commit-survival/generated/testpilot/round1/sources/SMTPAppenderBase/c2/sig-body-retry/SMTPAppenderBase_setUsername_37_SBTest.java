package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setUsername(String)}.
 */
public class SMTPAppenderBase_setUsername_37_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it for testing. All abstract methods return {@code null} because
     * they are not relevant for the {@code setUsername} behaviour.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject(Object eventObject) {
            return null;
        }

        @Override
        public String getBody(Object eventObject) {
            return null;
        }

        @Override
        public String getFrom() {
            return null;
        }

        @Override
        public String getTo() {
            return null;
        }

        /**
         * The {@code SMTPAppenderBase} class declares this method as abstract.
         * For the purpose of this test we can safely return {@code null}.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetUsername() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the initial state (should be null)
        assertNull(getUsernameViaReflection(appender));

        // Set a non‑null username and verify
        appender.setUsername("alice");
        assertEquals("alice", getUsernameViaReflection(appender));

        // Set the username to null and verify that the field is cleared
        appender.setUsername(null);
        assertNull(getUsernameViaReflection(appender));
    }

    /**
     * Helper that reads the private {@code username} field via reflection.
     * This works even if {@code SMTPAppenderBase} does not expose a public getter.
     */
    private static String getUsernameViaReflection(SMTPAppenderBase<?> appender) throws Exception {
        Field usernameField = SMTPAppenderBase.class.getDeclaredField("username");
        usernameField.setAccessible(true);
        return (String) usernameField.get(appender);
    }
}
