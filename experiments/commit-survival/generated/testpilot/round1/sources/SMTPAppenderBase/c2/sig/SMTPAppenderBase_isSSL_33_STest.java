package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SMTPAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#isSSL()}.
 */
public class SMTPAppenderBase_isSSL_33_STest {

    @Test
    @SuppressWarnings("unchecked")
    public void testIsSSL() {
        // Create a real‑method mock of the abstract class.
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the SSL flag should be false.
        assertFalse("SSL should be disabled by default", appender.isSSL());

        // Enable SSL and verify the getter reflects the change.
        appender.setSSL(true);
        assertTrue("SSL should be enabled after setSSL(true)", appender.isSSL());

        // Disable SSL again and verify.
        appender.setSSL(false);
        assertFalse("SSL should be disabled after setSSL(false)", appender.isSSL());
    }
}
