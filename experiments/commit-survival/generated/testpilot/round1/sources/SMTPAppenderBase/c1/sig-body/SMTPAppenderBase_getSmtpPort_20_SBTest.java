package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getSmtpPort()}.
 */
public class SMTPAppenderBase_getSmtpPort_20_SBTest {

    @Test
    public void testGetSmtpPort() {
        // Create a real‑method mock of the abstract class so we can call the concrete
        // setter/getter without having to implement all abstract methods.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Verify the default value (Logback defaults to 25)
        assertEquals(25, appender.getSmtpPort());

        // Change the port using the public setter and verify the getter reflects the change.
        int newPort = 587;
        appender.setSmtpPort(newPort);
        assertEquals(newPort, appender.getSmtpPort());
    }
}
