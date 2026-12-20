package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link SMTPAppenderBase#setUsername(String)}.
 */
public class SMTPAppenderBase_setUsername_37_STest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and invoke the protected {@code setUsername} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the setter behaviour.
        }

        /**
         * {@link SMTPAppenderBase} declares this method as abstract. For the purpose
         * of this test we can return {@code null} because the method is never used
         * by {@code setUsername}.
         */
        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetUsername() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // 1. Set a non‑null username and verify the internal field is updated.
        String user = "testUser";
        appender.setUsername(user);

        Field usernameField = SMTPAppenderBase.class.getDeclaredField("username");
        usernameField.setAccessible(true);
        Object storedValue = usernameField.get(appender);
        assertEquals("Username should be stored correctly", user, storedValue);

        // 2. Set the username to null and verify the field becomes null.
        appender.setUsername(null);
        storedValue = usernameField.get(appender);
        assertNull("Username should be null after setting null", storedValue);
    }
}
