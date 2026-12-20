package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link SMTPAppenderBase#getFrom()}.
 */
public class SMTPAppenderBase_getFrom_9_SBDTest {

    @Test
    public void testGetFrom() {
        // Create a real‑method mock of the abstract SMTPAppenderBase.
        SMTPAppenderBase<?> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Define the expected "From" address.
        String expectedFrom = "test@example.com";

        // Use the public setter to assign the value.
        appender.setFrom(expectedFrom);

        // Verify that the getter returns the same value.
        assertEquals("The getFrom() method should return the value set via setFrom()", expectedFrom, appender.getFrom());
    }
}
