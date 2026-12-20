package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setPassword(String)}.
 */
public class SMTPAppenderBase_setPassword_39_STest {

    @Test
    public void testSetPassword() throws Exception {
        // Create a real‑method mock of the abstract class so that the concrete
        // implementation of setPassword is exercised while we avoid having to
        // implement all abstract members.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>)
                Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. Normal non‑null password
        String pwd = "s3cr3tP@ss";
        appender.setPassword(pwd);

        // Use reflection to read the private field that stores the password.
        Field passwordField = SMTPAppenderBase.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        Object stored = passwordField.get(appender);
        assertEquals("Password should be stored exactly as supplied", pwd, stored);

        // 2. Null password – the field should be cleared (set to null)
        appender.setPassword(null);
        Object cleared = passwordField.get(appender);
        assertNull("Password should be null after setting null", cleared);
    }
}
