package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setMaxMessageSize(int)}.
 */
public class SyslogAppenderBase_setMaxMessageSize_12_STest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and inspect its protected state.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the maxMessageSize handling.
        }

        @Override
        protected Severity getSeverityForEvent(Object eventObject) {
            // Return a default severity – the actual value is irrelevant for this test.
            return Severity.INFO;
        }
    }

    /**
     * Verifies that {@code setMaxMessageSize(int)} updates the internal
     * {@code maxMessageSize} field for valid values and ignores non‑positive values.
     */
    @Test
    public void testSetMaxMessageSize() throws Exception {
        TestSyslogAppender appender = new TestSyslogAppender();

        // 1. The default value should be a positive number (the exact default is defined in the library).
        int defaultSize = (int) getField(appender, "maxMessageSize");
        assertTrue("Default maxMessageSize should be positive", defaultSize > 0);

        // 2. Setting a positive size must change the field.
        int newSize = 2048;
        appender.setMaxMessageSize(newSize);
        int afterPositive = (int) getField(appender, "maxMessageSize");
        assertEquals("maxMessageSize should be updated to the positive value supplied",
                newSize, afterPositive);

        // 3. Setting a non‑positive size must leave the field unchanged.
        appender.setMaxMessageSize(0);
        int afterInvalid = (int) getField(appender, "maxMessageSize");
        assertEquals("maxMessageSize should remain unchanged when a non‑positive value is supplied",
                newSize, afterInvalid);
    }

    /**
     * Utility that uses reflection to read the value of a (protected or private) field.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field's value
     * @throws Exception if reflection fails
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
