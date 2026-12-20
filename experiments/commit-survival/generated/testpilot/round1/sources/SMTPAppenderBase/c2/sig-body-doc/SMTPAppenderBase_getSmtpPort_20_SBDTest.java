package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getSmtpPort()}.
 */
public class SMTPAppenderBase_getSmtpPort_20_SBDTest {

    @Test
    public void testGetSmtpPort() {
        // Create a mock that calls real methods for non‑abstract members.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify the default SMTP port (as defined in SMTPAppenderBase) is 25.
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port using the public setter and verify the getter reflects the change.
        int newPort = 2525;
        appender.setSmtpPort(newPort);
        assertEquals("SMTP port should reflect the value set via setSmtpPort()", newPort, appender.getSmtpPort());
    }
}
