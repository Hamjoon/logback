package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getUsername()}.
 */
public class SMTPAppenderBase_getUsername_36_STest {

    @Test
    public void testGetUsername() {
        // Create a partial mock of the abstract class that calls real methods.
        SMTPAppenderBase<?> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the username should be null.
        assertNull("Username should be null before it is set", appender.getUsername());

        // Set a username and verify that the getter returns the same value.
        String expected = "testUser";
        appender.setUsername(expected);
        assertEquals("Getter should return the username that was set", expected, appender.getUsername());

        // Change the username to another value and verify again.
        String another = "anotherUser";
        appender.setUsername(another);
        assertEquals("Getter should reflect the most recent username set", another, appender.getUsername());
    }
}
