package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSSL(boolean)}.
 */
public class SMTPAppenderBase_setSSL_34_STest {

    @Test
    public void testSetSSL() throws Exception {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubject(Object event) {
                return "test-subject";
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
                // Not needed for this test – return null.
                return null;
            }

            @Override
            protected PatternLayoutBase<Object> makeNewFromPatternLayout(String pattern) {
                // Not needed for this test – return null.
                return null;
            }
        };

        // Initially enable STARTTLS so we can verify that setSSL disables it
        appender.setSTARTTLS(true);
        assertTrue("STARTTLS should be true before calling setSSL(true)",
                (Boolean) getPrivateField(appender, "starttls"));

        // Call setSSL(true) and verify the internal state
        appender.setSSL(true);
        assertTrue("SSL flag should be true after setSSL(true)", appender.isSSL());
        assertFalse("STARTTLS should be cleared when SSL is enabled",
                (Boolean) getPrivateField(appender, "starttls"));

        // Call setSSL(false) and verify that SSL flag is cleared while STARTTLS stays false
        appender.setSSL(false);
        assertFalse("SSL flag should be false after setSSL(false)", appender.isSSL());
        assertFalse("STARTTLS should remain false after disabling SSL",
                (Boolean) getPrivateField(appender, "starttls"));
    }

    /**
     * Utility method to read a private (or protected) field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
