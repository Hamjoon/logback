package ch.qos.logback.core.net;

import ch.qos.logback.core.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getFrom_9_SBTest {

    @Test
    public void testGetFrom() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // No‑op implementation for testing purposes
            }
        };

        // By default the 'from' field should be null
        assertNull("Default from address should be null", appender.getFrom());

        // Set a specific from address and verify the getter returns it
        String expectedFrom = "test@example.com";
        appender.setFrom(expectedFrom);
        assertEquals("Getter should return the value set via setFrom()", expectedFrom, appender.getFrom());
    }
}
