package ch.qos.logback.core.net;

import ch.qos.logback.classic.spi.ILoggingEvent;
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
        // Create a minimal concrete instance of the abstract class.
        SMTPAppenderBase<ILoggingEvent> appender = new SMTPAppenderBase<ILoggingEvent>() {
            @Override
            protected void append(ILoggingEvent eventObject) {
                // no‑op – we only need the instance for the setter test
            }
        };

        // By default the STARTTLS flag should be false (the default in Logback).
        assertFalse("STARTTLS should be false by default", (Boolean) getPrivateField(appender, "starttls"));

        // Enable STARTTLS and verify the internal state changes.
        appender.setSTARTTLS(true);
        assertTrue("STARTTLS should be true after setSTARTTLS(true)", (Boolean) getPrivateField(appender, "starttls"));

        // Disable STARTTLS again and verify.
        appender.setSTARTTLS(false);
        assertFalse("STARTTLS should be false after setSTARTTLS(false)", (Boolean) getPrivateField(appender, "starttls"));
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
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
