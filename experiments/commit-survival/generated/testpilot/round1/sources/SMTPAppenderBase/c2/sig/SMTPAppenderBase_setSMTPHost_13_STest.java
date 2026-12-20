package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SMTPAppender;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPHost_13_STest {

    @Test
    public void testSetSMTPHost() throws Exception {
        // Arrange: create a concrete SMTPAppender (subclass of SMTPAppenderBase)
        SMTPAppender appender = new SMTPAppender();

        // Act & Assert 1: set a normal host name and verify the private field is updated
        String host1 = "mail.example.com";
        appender.setSMTPHost(host1);
        Field smtpHostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        smtpHostField.setAccessible(true);
        Object value1 = smtpHostField.get(appender);
        assertEquals("SMTP host should be set to the provided value", host1, value1);

        // Act & Assert 2: set null and verify the field becomes null
        appender.setSMTPHost(null);
        Object value2 = smtpHostField.get(appender);
        assertNull("SMTP host should be null after setting null", value2);

        // Act & Assert 3: set an empty string and verify the field reflects it
        String host3 = "";
        appender.setSMTPHost(host3);
        Object value3 = smtpHostField.get(appender);
        assertEquals("SMTP host should accept empty string", host3, value3);
    }
}
