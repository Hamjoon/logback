package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setJndiLocation_42_SBTest {

    @Test
    public void testSetJndiLocation() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op – we only need the setter/getter behaviour
            }
        };

        // Verify that a non‑null value is stored correctly
        String location = "java:comp/env/mail/Session";
        appender.setJndiLocation(location);
        assertEquals("JNDI location should be set to the provided value",
                     location, appender.getJndiLocation());

        // Verify that setting null clears the field
        appender.setJndiLocation(null);
        assertNull("JNDI location should be null after setting null",
                   appender.getJndiLocation());
    }
}
