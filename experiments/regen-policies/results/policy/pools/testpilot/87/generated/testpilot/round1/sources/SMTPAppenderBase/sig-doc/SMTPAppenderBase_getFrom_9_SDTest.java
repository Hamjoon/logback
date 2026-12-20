package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getFrom()}.
 */
public class SMTPAppenderBase_getFrom_9_SDTest {

    @Test
    public void testGetFrom() {
        // Create a real‑method mock of the abstract class so that concrete methods
        // (including the getter/setter) operate on the actual fields.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // By default the 'from' field should be null.
        assertNull("Default from address should be null", appender.getFrom());

        // Set a value using the public setter and verify the getter returns it.
        String expected = "tester@example.com";
        appender.setFrom(expected);
        assertEquals("Getter should return the value set via setter", expected, appender.getFrom());
    }
}
