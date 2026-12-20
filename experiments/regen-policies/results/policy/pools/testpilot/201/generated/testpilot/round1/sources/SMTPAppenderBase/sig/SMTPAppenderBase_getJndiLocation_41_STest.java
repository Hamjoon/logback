package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getJndiLocation()}.
 */
public class SMTPAppenderBase_getJndiLocation_41_STest {

    @Test
    public void testGetJndiLocation() {
        // Create a mock of the abstract class that calls real methods for concrete implementations.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the JNDI location should be null.
        assertNull("JNDI location should be null before it is set", appender.getJndiLocation());

        // Set a JNDI location using the public setter.
        String expectedLocation = "java:comp/env/mail/Session";
        appender.setJndiLocation(expectedLocation);

        // Verify that the getter returns the value that was set.
        assertEquals("Getter should return the value set via setter", expectedLocation, appender.getJndiLocation());

        // Change the value to another string and verify again.
        String anotherLocation = "java:global/jndi/Resource";
        appender.setJndiLocation(anotherLocation);
        assertEquals("Getter should reflect the most recent value set", anotherLocation, appender.getJndiLocation());
    }
}
