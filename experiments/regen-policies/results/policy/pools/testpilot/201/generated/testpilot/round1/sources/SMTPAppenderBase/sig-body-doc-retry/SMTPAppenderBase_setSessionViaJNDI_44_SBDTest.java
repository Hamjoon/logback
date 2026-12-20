package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import ch.qos.logback.core.pattern.PatternLayout;

/**
 * Tests for {@link SMTPAppenderBase#setSessionViaJNDI(boolean)}.
 */
public class SMTPAppenderBase_setSessionViaJNDI_44_SBDTest {

    /**
     * Verifies that the {@code sessionViaJNDI} flag is correctly updated by the
     * {@code setSessionViaJNDI} method.
     */
    @Test
    public void testSetSessionViaJNDI() throws Exception {
        // Create a minimal concrete instance of the abstract class.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String getSubject(Object event) {
                return null;
            }

            @Override
            protected String getBody(Object event) {
                return null;
            }

            @Override
            public String getFrom() {
                return null;
            }

            @Override
            public String[] getTo() {
                return null;
            }

            @Override
            protected void append(Object eventObject) {
                // no‑op
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String toPattern) {
                // Not needed for this test
                return null;
            }
        };

        // By default the flag should be false.
        assertFalse("Default value of sessionViaJNDI should be false",
                (boolean) readField(appender, "sessionViaJNDI"));

        // Set to true and verify.
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setting true",
                (boolean) readField(appender, "sessionViaJNDI"));

        // Set back to false and verify.
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setting false",
                (boolean) readField(appender, "sessionViaJNDI"));
    }

    /**
     * Utility that uses reflection to read a (possibly private) field from an object.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object readField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
