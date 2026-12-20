package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setFrom_11_STest {

    @Test
    public void testSetFrom() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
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

        // Initially the 'from' field should be null
        assertNull(appender.getFrom());

        // Set a normal e‑mail address with surrounding whitespace
        String rawAddress = "  user@example.com  ";
        appender.setFrom(rawAddress);

        // The address should be stored trimmed
        assertEquals("user@example.com", appender.getFrom());

        // Setting the address to null should clear the field
        appender.setFrom(null);
        assertNull(appender.getFrom());
    }
}
