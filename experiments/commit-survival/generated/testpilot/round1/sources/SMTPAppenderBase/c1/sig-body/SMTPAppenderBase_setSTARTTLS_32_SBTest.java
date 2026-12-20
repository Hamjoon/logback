package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSTARTTLS_32_SBTest {

    @Test
    public void testSetSTARTTLS() throws Exception {
        // Create a real‑method mock of the abstract class so that the actual field is present.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Initially the flag should be false (default value of a boolean field).
        assertFalse((Boolean) getField(appender, "starttls"));

        // Set to true and verify.
        appender.setSTARTTLS(true);
        assertTrue((Boolean) getField(appender, "starttls"));

        // Set back to false and verify again.
        appender.setSTARTTLS(false);
        assertFalse((Boolean) getField(appender, "starttls"));
    }

    /**
     * Utility method to read a (possibly private/protected) field via reflection.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
