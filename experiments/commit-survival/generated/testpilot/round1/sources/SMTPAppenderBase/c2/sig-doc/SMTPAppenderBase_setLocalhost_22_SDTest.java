package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setLocalhost(String)}.
 */
public class SMTPAppenderBase_setLocalhost_22_SDTest {

    @Test
    public void testSetLocalhost() {
        // Preserve the original value (if any) so we can restore it after the test.
        final String original = System.getProperty("mail.smtp.localhost");

        // Create a real‑method mock of the abstract class.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        try {
            // 1. Set a non‑null localhost value and verify the system property is set.
            String testHost = "my.test.host";
            appender.setLocalhost(testHost);
            assertEquals("System property should reflect the value passed to setLocalhost",
                    testHost, System.getProperty("mail.smtp.localhost"));

            // 2. Set the localhost to null and verify the system property is cleared.
            appender.setLocalhost(null);
            assertNull("System property should be cleared when setLocalhost(null) is called",
                    System.getProperty("mail.smtp.localhost"));
        } finally {
            // Restore the original property to avoid side‑effects for other tests.
            if (original != null) {
                System.setProperty("mail.smtp.localhost", original);
            } else {
                System.clearProperty("mail.smtp.localhost");
            }
        }
    }
}
