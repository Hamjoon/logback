package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getFrom()}.
 */
public class SMTPAppenderBase_getFrom_9_SBDTest {

    @Test
    public void testGetFrom() {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify the default value is null.
        assertNull("Default 'from' should be null", appender.getFrom());

        // Set a value using the public setter and verify the getter returns it.
        String expected = "sender@example.com";
        appender.setFrom(expected);
        assertEquals("Getter should return the value set via setter", expected, appender.getFrom());
    }
}
