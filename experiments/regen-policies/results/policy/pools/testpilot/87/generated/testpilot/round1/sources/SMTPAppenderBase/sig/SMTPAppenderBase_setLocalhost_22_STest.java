package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setLocalhost_22_STest {

    @Test
    public void testSetLocalhost() {
        // Create a concrete instance of the abstract SMTPAppenderBase using an anonymous subclass
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }
        };

        // By default the localhost property should be null (or whatever the implementation defaults to)
        // We only assert that after setting it we get the exact value we supplied.
        assertNull("Initial localhost should be null", appender.getLocalhost());

        // Set a non‑null hostname and verify it is stored correctly
        String testHost = "mail.example.com";
        appender.setLocalhost(testHost);
        assertEquals("localhost should be set to the supplied value", testHost, appender.getLocalhost());

        // Set the hostname to null and verify the property becomes null again
        appender.setLocalhost(null);
        assertNull("localhost should be null after setting null", appender.getLocalhost());
    }
}
