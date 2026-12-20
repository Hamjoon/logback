package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import ch.qos.logback.core.pattern.PatternLayout;

/**
 * Tests for {@link SMTPAppenderBase#setUsername(String)}.
 */
public class SMTPAppenderBase_setUsername_37_SBTest {

    @Test
    public void testSetUsername() throws Exception {
        // Create a concrete instance of the otherwise abstract SMTPAppenderBase.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            public String getSubject() {
                // Minimal implementation – the subject is not used in this test.
                return "test-subject";
            }

            @Override
            public PatternLayout makeNewToPatternLayout(String pattern) {
                // Not needed for this test; return a dummy value.
                return null;
            }
        };

        // ---- Test setting a non‑null username ----
        String expectedUser = "alice@example.com";
        appender.setUsername(expectedUser);

        // Use reflection to read the private 'username' field.
        Field usernameField = SMTPAppenderBase.class.getDeclaredField("username");
        usernameField.setAccessible(true);
        Object actualUser = usernameField.get(appender);

        assertEquals("Username should be stored exactly as supplied", expectedUser, actualUser);

        // ---- Test setting a null username (should simply store null) ----
        appender.setUsername(null);
        Object actualNull = usernameField.get(appender);
        assertNull("Username should be null after setting null", actualNull);
    }
}
