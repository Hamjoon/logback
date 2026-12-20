package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setPassword_39_STest {

    @Test
    public void testSetPassword() throws Exception {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override protected String getSubject() { return "test-subject"; }
            @Override protected String getFrom() { return "from@example.com"; }
            @Override protected String getTo() { return "to@example.com"; }
            @Override protected String getSMTPHost() { return "localhost"; }
            @Override protected int getSMTPPort() { return 25; }
            @Override protected String getSMTPProtocol() { return "smtp"; }
            @Override protected String getSMTPUsername() { return null; }
            @Override protected String getSMTPPassword() { return null; }
        };

        // Use reflection to access the private 'password' field
        Field passwordField = SMTPAppenderBase.class.getDeclaredField("password");
        passwordField.setAccessible(true);

        // First, set a non‑null password and verify the field is updated
        String secret = "s3cr3tP@ss";
        appender.setPassword(secret);
        assertEquals("Password should be set to the provided value", secret, passwordField.get(appender));

        // Then, set the password to null and verify the field becomes null
        appender.setPassword(null);
        assertNull("Password should be null after setting null", passwordField.get(appender));
    }
}
