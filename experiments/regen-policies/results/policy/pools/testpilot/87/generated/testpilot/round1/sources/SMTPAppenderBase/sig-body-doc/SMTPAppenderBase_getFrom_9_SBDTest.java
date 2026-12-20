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
        // Create a real‑method mock of the abstract class.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // By default the "from" field should be null.
        assertNull("Default value of from should be null", appender.getFrom());

        // Set a value and verify that getFrom returns it.
        String expectedFrom = "sender@example.com";
        appender.setFrom(expectedFrom);
        assertEquals("getFrom should return the value set via setFrom", expectedFrom, appender.getFrom());
    }
}
