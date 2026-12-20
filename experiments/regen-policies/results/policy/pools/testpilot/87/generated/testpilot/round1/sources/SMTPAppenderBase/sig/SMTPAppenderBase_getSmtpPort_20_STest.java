package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getSmtpPort()}.
 */
public class SMTPAppenderBase_getSmtpPort_20_STest {

    @Test
    public void testGetSmtpPort() {
        // Create a real‑method mock of the abstract class so that we can invoke
        // the concrete getter/setter without having to implement the whole subclass.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default Logback uses port 25 for SMTP.
        int defaultPort = appender.getSmtpPort();
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Change the port and verify the getter reflects the new value.
        int newPort = 587;
        appender.setSmtpPort(newPort);
        assertEquals("SMTP port should reflect the value set via setSmtpPort()", newPort, appender.getSmtpPort());
    }
}
