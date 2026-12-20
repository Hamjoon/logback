package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#isSessionViaJNDI()}.
 */
public class SMTPAppenderBase_isSessionViaJNDI_43_SBTest {

    @Test
    public void testIsSessionViaJNDI() {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the flag should be false.
        assertFalse("Default sessionViaJNDI should be false", appender.isSessionViaJNDI());

        // Set the flag to true and verify.
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setting to true", appender.isSessionViaJNDI());

        // Set the flag back to false and verify again.
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setting to false", appender.isSessionViaJNDI());
    }
}
