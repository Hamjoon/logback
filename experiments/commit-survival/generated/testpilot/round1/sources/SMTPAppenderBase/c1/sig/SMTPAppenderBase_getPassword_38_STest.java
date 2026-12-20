package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getPassword()}.
 */
public class SMTPAppenderBase_getPassword_38_STest {

    @Test
    public void testGetPassword() {
        // Create a real‑method mock of the abstract class so we can invoke the concrete
        // getter/setter logic without having to implement the whole appender.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the password should be null.
        assertNull("Password should be null before it is set", appender.getPassword());

        // Set a password and verify that the getter returns the same value.
        String expected = "s3cr3tP@ssw0rd";
        appender.setPassword(expected);
        assertEquals("Getter should return the password that was set", expected, appender.getPassword());

        // Change the password to another value (including empty string) and verify again.
        String another = "";
        appender.setPassword(another);
        assertEquals("Getter should reflect the latest password value", another, appender.getPassword());
    }
}
