package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getPassword_38_STest {

    @Test
    public void testGetPassword() {
        // Use the concrete SMTPAppender (which extends SMTPAppenderBase) to avoid having to
        // implement the abstract methods of SMTPAppenderBase.
        SMTPAppenderBase appender = new SMTPAppender();

        // By default the password should be null
        assertNull("Password should be null before it is set", appender.getPassword());

        // Set a password and verify that the getter returns the same value
        String expectedPassword = "s3cr3tP@ssw0rd";
        appender.setPassword(expectedPassword);
        assertEquals("Getter should return the password that was set", expectedPassword, appender.getPassword());
    }
}
