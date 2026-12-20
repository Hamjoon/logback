package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getLocalhost_21_SBTest {

    @Test
    public void testGetLocalhost() {
        // Create a concrete instance of the abstract SMTPAppenderBase via an anonymous subclass
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing
            }
        };

        // By default, localhost should be null (no value has been set)
        assertNull("Expected localhost to be null before any setter call", appender.getLocalhost());

        // Set a specific localhost value and verify that the getter returns it
        String expectedHost = "myhost.example.com";
        appender.setLocalhost(expectedHost);
        assertEquals("Getter should return the value set via setLocalhost()", expectedHost, appender.getLocalhost());
    }
}
