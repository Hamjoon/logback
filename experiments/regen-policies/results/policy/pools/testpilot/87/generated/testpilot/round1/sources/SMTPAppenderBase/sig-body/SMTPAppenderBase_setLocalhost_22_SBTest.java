package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#setLocalhost(String)}.
 */
public class SMTPAppenderBase_setLocalhost_22_SBTest {

    @Test
    public void testSetLocalhost() {
        // Create a real‑method mock of the abstract class.
        // CALLS_REAL_METHODS makes concrete methods (like setLocalhost/getLocalhost) behave normally,
        // while abstract methods are left as no‑ops.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify the default value is null (as defined in the class)
        assertNull("Default localhost should be null", appender.getLocalhost());

        // Set a new localhost value
        String expectedHost = "mail.example.com";
        appender.setLocalhost(expectedHost);

        // The getter should now return the value we set
        assertEquals("Localhost should be set to the provided value", expectedHost, appender.getLocalhost());
    }
}
