package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_SDTest {

    @Test
    public void testSetSmtpPort() throws Exception {
        // Create a real‑method mock of the abstract class. All concrete methods (including setSmtpPort)
        // will be executed, while abstract methods are left unimplemented (they are never called in this test).
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // -----------------------------------------------------------------
        // 1. Verify the default SMTP port (the value defined in the source is 25)
        // -----------------------------------------------------------------
        Field portField = SMTPAppenderBase.class.getDeclaredField("smtpPort");
        portField.setAccessible(true);
        int defaultPort = (int) portField.get(appender);
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // -----------------------------------------------------------------
        // 2. Change the port using the setter and verify the internal state
        // -----------------------------------------------------------------
        int newPort = 587; // a common alternative SMTP port
        appender.setSmtpPort(newPort);

        int updatedPort = (int) portField.get(appender);
        assertEquals("SMTP port should be updated to the value supplied to setSmtpPort()", newPort, updatedPort);
    }
}
