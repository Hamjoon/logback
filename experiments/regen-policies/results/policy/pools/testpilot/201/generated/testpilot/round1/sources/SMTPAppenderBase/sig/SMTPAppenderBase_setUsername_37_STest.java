package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#setUsername(String)}.
 */
public class SMTPAppenderBase_setUsername_37_STest {

    @Test
    public void testSetUsername() throws Exception {
        // Create a real‑method mock of the abstract class so that we can invoke the concrete
        // setUsername method while leaving abstract methods unimplemented.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Access the private 'username' field via reflection.
        Field usernameField = SMTPAppenderBase.class.getDeclaredField("username");
        usernameField.setAccessible(true);

        // 1. Normal non‑null value
        String testUser = "testUser";
        appender.setUsername(testUser);
        assertEquals("Username should be set to the provided value", testUser, usernameField.get(appender));

        // 2. Null value – should clear the field
        appender.setUsername(null);
        assertNull("Username should be null after setting null", usernameField.get(appender));
    }
}
