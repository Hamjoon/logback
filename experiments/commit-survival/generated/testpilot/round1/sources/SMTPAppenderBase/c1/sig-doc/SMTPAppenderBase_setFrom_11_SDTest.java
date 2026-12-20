package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SMTPAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setFrom_11_SDTest {

    @Test
    public void testSetFrom() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // Initially the 'from' field should be null
        assertNull("Initial from should be null", appender.from);

        // Set a valid e‑mail address and verify the field is updated
        String email = "sender@example.com";
        appender.setFrom(email);
        assertEquals("From should be set to the provided e‑mail address", email, appender.from);

        // Setting the value to null should clear the field
        appender.setFrom(null);
        assertNull("From should be null after setting null", appender.from);
    }
}
