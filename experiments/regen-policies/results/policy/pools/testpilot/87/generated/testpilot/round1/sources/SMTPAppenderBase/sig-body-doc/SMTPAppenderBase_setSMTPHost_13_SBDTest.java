package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPHost_13_SBDTest {

    @Test
    public void testSetSMTPHost() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubject(Object eventObject) {
                return "subject";
            }

            @Override
            protected String makeBody(Object eventObject) {
                return "body";
            }
        };

        // First, set a non‑null host and verify the private field is updated
        String host1 = "mail.example.com";
        appender.setSMTPHost(host1);

        Field smtpHostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        smtpHostField.setAccessible(true);
        String actualHost1 = (String) smtpHostField.get(appender);
        assertEquals("The smtpHost field should contain the value passed to setSMTPHost", host1, actualHost1);

        // Then, set a null host and verify the field becomes null
        appender.setSMTPHost(null);
        String actualHost2 = (String) smtpHostField.get(appender);
        assertNull("The smtpHost field should be null after passing null to setSMTPHost", actualHost2);
    }
}
