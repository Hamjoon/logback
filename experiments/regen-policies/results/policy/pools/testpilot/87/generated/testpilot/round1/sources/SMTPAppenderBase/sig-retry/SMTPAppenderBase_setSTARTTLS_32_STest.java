package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link SMTPAppenderBase#setSTARTTLS(boolean)}.
 * The test creates a minimal concrete subclass of the abstract
 * {@code SMTPAppenderBase} and verifies that the internal {@code starttls}
 * flag is correctly updated by the setter.
 */
public class SMTPAppenderBase_setSTARTTLS_32_STest {

    @Test
    public void testSetSTARTTLS() throws Exception {
        // Minimal concrete implementation of the abstract class.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op – we only need the instance for the setter test
            }

            // The abstract methods required by SMTPAppenderBase.
            // They are not used in this test, so a simple {@code null}
            // implementation is sufficient.
            @Override
            protected ch.qos.logback.core.pattern.PatternLayout makeNewToPatternLayout(String pattern) {
                return null;
            }

            @Override
            protected ch.qos.logback.core.pattern.PatternLayout makeNewSubjectPatternLayout(String pattern) {
                return null;
            }
        };

        // By default the STARTTLS flag should be false (the default in Logback).
        assertFalse("STARTTLS should be false by default",
                (Boolean) getPrivateField(appender, "starttls"));

        // Enable STARTTLS and verify the internal state changes.
        appender.setSTARTTLS(true);
        assertTrue("STARTTLS should be true after setSTARTTLS(true)",
                (Boolean) getPrivateField(appender, "starttls"));

        // Disable STARTTLS again and verify.
        appender.setSTARTTLS(false);
        assertFalse("STARTTLS should be false after setSTARTTLS(false)",
                (Boolean) getPrivateField(appender, "starttls"));
    }

    /**
     * Utility that uses reflection to read a private field from an object.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        // The field is declared in the superclass (SMTPAppenderBase).
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
