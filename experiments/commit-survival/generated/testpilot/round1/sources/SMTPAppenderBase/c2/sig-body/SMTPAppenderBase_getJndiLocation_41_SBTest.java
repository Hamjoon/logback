package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SMTPAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getJndiLocation_41_SBTest {

    @Test
    public void testGetJndiLocation() {
        // Create a concrete SMTPAppender (subclass of SMTPAppenderBase)
        SMTPAppender appender = new SMTPAppender();

        // By default the JNDI location should be null
        assertNull("JNDI location should be null before it is set", appender.getJndiLocation());

        // Set a JNDI location and verify the getter returns the same value
        String expectedLocation = "java:comp/env/mail/Session";
        appender.setJndiLocation(expectedLocation);
        assertEquals("JNDI location getter should return the value set via setter",
                     expectedLocation, appender.getJndiLocation());
    }
}
