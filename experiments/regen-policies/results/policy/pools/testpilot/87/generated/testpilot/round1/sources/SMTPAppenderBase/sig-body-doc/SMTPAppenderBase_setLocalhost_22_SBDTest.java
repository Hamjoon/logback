package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setLocalhost(String)}.
 */
public class SMTPAppenderBase_setLocalhost_22_SBDTest {

    @Test
    public void testSetLocalhost() throws Exception {
        // Preserve the original system property so we can restore it after the test
        final String original = System.getProperty("mail.smtp.localhost");

        // Create a real‑method mock of the abstract class – all concrete methods (including setLocalhost)
        // will be executed, while the rest are stubbed.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        try {
            // ---- set a non‑null localhost value ---------------------------------
            String host = "my.test.host";
            appender.setLocalhost(host);

            // Verify the system property was set
            assertEquals("System property should reflect the value passed to setLocalhost",
                    host, System.getProperty("mail.smtp.localhost"));

            // Verify the internal field was updated (reflection because the field is protected)
            Field f = SMTPAppenderBase.class.getDeclaredField("localhost");
            f.setAccessible(true);
            assertEquals("Internal field should be updated", host, f.get(appender));

            // ---- set a null localhost value (should clear the property) ---------
            appender.setLocalhost(null);

            // System property must be cleared
            assertNull("System property should be cleared when null is passed",
                    System.getProperty("mail.smtp.localhost"));

            // Internal field must be null
            assertNull("Internal field should be null after passing null",
                    f.get(appender));

        } finally {
            // Restore original system property to avoid side‑effects for other tests
            if (original != null) {
                System.setProperty("mail.smtp.localhost", original);
            } else {
                System.clearProperty("mail.smtp.localhost");
            }
        }
    }
}
