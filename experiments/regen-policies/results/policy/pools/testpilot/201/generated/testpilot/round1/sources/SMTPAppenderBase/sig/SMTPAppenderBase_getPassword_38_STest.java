package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SMTPAppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getPassword_38_STest {

    @Test
    public void testGetPassword() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // No‑op for testing purposes
            }
        };

        // By default the password should be null
        assertNull("Password should be null before it is set", appender.getPassword());

        // Set a password and verify that the getter returns the same value
        String expectedPassword = "s3cr3tP@ssw0rd";
        appender.setPassword(expectedPassword);
        assertEquals("Getter should return the password that was set", expectedPassword, appender.getPassword());
    }
}
