package ch.qos.logback.core.net;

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
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify default value (should be false).
        assertFalse("STARTTLS should be false by default", appender.isSTARTTLS());

        // Set to true and verify.
        appender.setSTARTTLS(true);
        assertTrue("STARTTLS should be true after setting to true", appender.isSTARTTLS());

        // Set back to false and verify again.
        appender.setSTARTTLS(false);
        assertFalse("STARTTLS should be false after setting to false", appender.isSTARTTLS());
    }
}
