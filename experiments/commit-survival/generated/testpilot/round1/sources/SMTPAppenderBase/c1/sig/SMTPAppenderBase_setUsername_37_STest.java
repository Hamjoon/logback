package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link SMTPAppenderBase#setUsername(String)}.
 */
public class SMTPAppenderBase_setUsername_37_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {
        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public void setLayout(Layout<Object> layout) {
            // no‑op
        }

        @Override
        public String getSubject() {
            return null;
        }

        @Override
        public void setSubject(String subject) {
            // no‑op
        }
    }

    @Test
    public void testSetUsername() throws Exception {
        TestAppender appender = new TestAppender();

        // Access the protected 'username' field via reflection.
        Field usernameField = SMTPAppenderBase.class.getDeclaredField("username");
        usernameField.setAccessible(true);

        // Initially the username should be null.
        assertNull("Username should be null before setting", usernameField.get(appender));

        // Set a non‑null username and verify.
        String expected = "alice@example.com";
        appender.setUsername(expected);
        assertEquals("Username should be set to the provided value", expected,
                usernameField.get(appender));

        // Set username to null and verify that the field is cleared.
        appender.setUsername(null);
        assertNull("Username should be null after setting to null", usernameField.get(appender));
    }
}
