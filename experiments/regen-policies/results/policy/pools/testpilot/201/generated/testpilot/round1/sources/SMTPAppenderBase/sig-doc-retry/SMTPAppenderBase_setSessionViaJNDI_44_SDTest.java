package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;

/**
 * Tests for {@link SMTPAppenderBase#setSessionViaJNDI(boolean)}.
 */
public class SMTPAppenderBase_setSessionViaJNDI_44_SDTest {

    /**
     * Verifies that the {@code sessionViaJNDI} flag inside {@link SMTPAppenderBase}
     * is correctly updated by {@code setSessionViaJNDI(boolean)}. The test uses
     * reflection to read the private field because the class does not expose a
     * public getter.
     */
    @Test
    public void testSetSessionViaJNDI() throws Exception {
        // Create a concrete instance of the abstract SMTPAppenderBase.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op – we only need the instance for the flag test
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Minimal layout implementation required to make the class concrete.
                final String p = pattern;
                return new LayoutBase<Object>() {
                    @Override
                    public String doLayout(Object event) {
                        // simply return the pattern (or any constant string)
                        return p;
                    }
                };
            }
        };

        // 1. The default value must be false (as documented).
        assertFalse("sessionViaJNDI should be false by default",
                (boolean) getPrivateField(appender, "sessionViaJNDI"));

        // 2. Setting the flag to true must change the internal state.
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setSessionViaJNDI(true)",
                (boolean) getPrivateField(appender, "sessionViaJNDI"));

        // 3. Setting the flag back to false must revert the internal state.
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setSessionViaJNDI(false)",
                (boolean) getPrivateField(appender, "sessionViaJNDI"));
    }

    /**
     * Utility method that uses reflection to read a private field from an object.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getSuperclass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
