package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getSmtpPort()}.
 */
public class SMTPAppenderBase_getSmtpPort_20_SBTest {

    @Test
    public void testGetSmtpPort() {
        // Create a real‑method mock that also invokes the real constructor.
        // This ensures that the default field values (e.g. smtpPort = 25) are
        // correctly initialised before we call the getter.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.withSettings()
                        .useConstructor()
                        .defaultAnswer(Mockito.CALLS_REAL_METHODS));

        // Verify the default value (Logback defaults to 25)
        assertEquals(25, appender.getSmtpPort());

        // Change the port using the public setter and verify the getter reflects the change.
        int newPort = 587;
        appender.setSmtpPort(newPort);
        assertEquals(newPort, appender.getSmtpPort());
    }
}
