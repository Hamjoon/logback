package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.net.SMTPAppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPHost_13_STest {

    @Test
    public void testSetSMTPHost() throws Exception {
        // Create a real‑method mock of the abstract class so that concrete methods (like setSMTPHost)
        // are executed while abstract methods are left as no‑ops.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // First, set a normal host name and verify the private field is updated.
        String host1 = "mail.example.com";
        appender.setSMTPHost(host1);

        Field smtpHostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        smtpHostField.setAccessible(true);
        String actualHost1 = (String) smtpHostField.get(appender);
        assertEquals("SMTP host should be set to the supplied value", host1, actualHost1);

        // Next, set the host to null and verify the field reflects the change.
        appender.setSMTPHost(null);
        String actualHost2 = (String) smtpHostField.get(appender);
        assertNull("SMTP host should be null after setting null", actualHost2);
    }
}
