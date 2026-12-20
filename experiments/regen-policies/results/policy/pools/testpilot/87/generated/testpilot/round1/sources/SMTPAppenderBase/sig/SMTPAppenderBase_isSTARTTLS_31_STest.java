package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#isSTARTTLS()}.
 */
public class SMTPAppenderBase_isSTARTTLS_31_STest {

    @Test
    public void testIsSTARTTLS() {
        // Create a real‑method mock of the abstract class.
        SMTPAppenderBase<?> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the STARTTLS flag should be false.
        assertFalse("STARTTLS should be false by default", appender.isSTARTTLS());

        // After setting it to true, the getter must reflect the change.
        appender.setSTARTTLS(true);
        assertTrue("STARTTLS should be true after setting to true", appender.isSTARTTLS());

        // Setting it back to false must be reflected as well.
        appender.setSTARTTLS(false);
        assertFalse("STARTTLS should be false after setting to false", appender.isSTARTTLS());
    }
}
