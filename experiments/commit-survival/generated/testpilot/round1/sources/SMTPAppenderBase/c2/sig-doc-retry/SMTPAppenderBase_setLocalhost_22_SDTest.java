package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setLocalhost(String)}.
 *
 * The {@code setLocalhost} method only stores the supplied value in the
 * {@code localhost} field; it does **not** manipulate the
 * {@code mail.smtp.localhost} system property (that is done later, when the
 * appender is started).  This test therefore verifies that the field is set
 * correctly and that the system property remains untouched.
 */
public class SMTPAppenderBase_setLocalhost_22_SDTest {

    @Test
    public void testSetLocalhost() throws Exception {
        // Preserve the original system property (if any) so we can restore it later.
        final String original = System.getProperty("mail.smtp.localhost");

        // Create a real‑method mock of the abstract class.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Obtain a reference to the private 'localhost' field via reflection.
        Field localhostField = SMTPAppenderBase.class.getDeclaredField("localhost");
        localhostField.setAccessible(true);

        try {
            // 1. Set a non‑null localhost value and verify the field is updated.
            String testHost = "my.test.host";
            appender.setLocalhost(testHost);
            assertEquals("The 'localhost' field should contain the value passed to setLocalhost",
                    testHost, localhostField.get(appender));

            // The system property must remain unchanged.
            assertEquals("setLocalhost should not modify the system property",
                    original, System.getProperty("mail.smtp.localhost"));

            // 2. Set the localhost to null and verify the field is cleared.
            appender.setLocalhost(null);
            assertNull("The 'localhost' field should be null after setLocalhost(null)",
                    localhostField.get(appender));

            // The system property must still be unchanged.
            assertEquals("setLocalhost(null) should not modify the system property",
                    original, System.getProperty("mail.smtp.localhost"));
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
