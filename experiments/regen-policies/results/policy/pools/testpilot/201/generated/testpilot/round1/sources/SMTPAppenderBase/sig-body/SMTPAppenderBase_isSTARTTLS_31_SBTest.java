package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#isSTARTTLS()}.
 */
public class SMTPAppenderBase_isSTARTTLS_31_SBTest {

    @Test
    public void testIsSTARTTLS() {
        // Create a real‑method mock of the abstract class so that we can call the
        // concrete setter/getter without having to implement the abstract methods.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Default value should be false (as defined in the source).
        assertFalse("STARTTLS should be false by default", appender.isSTARTTLS());

        // Turn STARTTLS on and verify.
        appender.setSTARTTLS(true);
        assertTrue("STARTTLS should be true after setting to true", appender.isSTARTTLS());

        // Turn STARTTLS off again and verify.
        appender.setSTARTTLS(false);
        assertFalse("STARTTLS should be false after setting to false", appender.isSTARTTLS());
    }
}
