package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setUsername(String)}.
 */
public class SMTPAppenderBase_setUsername_37_SBTest {

    /**
     * Verifies that {@code setUsername} stores the supplied value in the
     * {@code username} field and that the value can be retrieved via the
     * {@code getUsername} method (if present) or via reflection.
     */
    @Test
    public void testSetUsername() throws Exception {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeSubjectLayout() {
                // Not needed for this test.
                return null;
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Not needed for this test.
                return null;
            }
        };

        // ---- first scenario: normal non‑null username ----
        String expected = "testUser";
        appender.setUsername(expected);

        // Prefer the public getter if it exists.
        String actual;
        try {
            actual = (String) SMTPAppenderBase.class.getMethod("getUsername").invoke(appender);
        } catch (NoSuchMethodException e) {
            // Fall back to reflection on the private field.
            Field f = SMTPAppenderBase.class.getDeclaredField("username");
            f.setAccessible(true);
            actual = (String) f.get(appender);
        }
        assertEquals("Username should be stored correctly", expected, actual);

        // ---- second scenario: null username ----
        appender.setUsername(null);
        try {
            actual = (String) SMTPAppenderBase.class.getMethod("getUsername").invoke(appender);
        } catch (NoSuchMethodException e) {
            Field f = SMTPAppenderBase.class.getDeclaredField("username");
            f.setAccessible(true);
            actual = (String) f.get(appender);
        }
        assertNull("Username should be null after setting null", actual);
    }
}
