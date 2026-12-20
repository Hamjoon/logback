package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setLocalhost(String)}.
 *
 * The {@code setLocalhost} method only stores the value in the {@code localhost}
 * field; the corresponding system property {@code mail.smtp.localhost} is set
 * when the appender is started.  This test therefore verifies both the
 * field update and the behaviour of {@code start()} with respect to the system
 * property.
 */
public class SMTPAppenderBase_setLocalhost_22_SBDTest {

    @Test
    public void testSetLocalhost() throws Exception {
        // Preserve the original system property so we can restore it after the test
        final String original = System.getProperty("mail.smtp.localhost");

        // Create a real‑method mock of the abstract class – all concrete methods
        // (including setLocalhost and start) will be executed, while the rest are stubbed.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Access the protected field "localhost" via reflection
        Field localhostField = SMTPAppenderBase.class.getDeclaredField("localhost");
        localhostField.setAccessible(true);

        try {
            // --------------------------------------------------------------
            // 1. Set a non‑null localhost value
            // --------------------------------------------------------------
            String host = "my.test.host";
            appender.setLocalhost(host);

            // The field must be updated immediately
            assertEquals("Internal field should be updated", host, localhostField.get(appender));

            // The system property is *not* set until the appender is started
            assertEquals("System property must remain unchanged before start()",
                    original, System.getProperty("mail.smtp.localhost"));

            // Starting the appender should propagate the value to the system property
            appender.start();
            assertEquals("System property should reflect the value after start()",
                    host, System.getProperty("mail.smtp.localhost"));

            // --------------------------------------------------------------
            // 2. Set a null localhost value (should clear the internal field)
            // --------------------------------------------------------------
            appender.setLocalhost(null);
            assertNull("Internal field should be null after passing null", localhostField.get(appender));

            // The system property is *not* cleared automatically; it stays as it was
            // (this is the behaviour of SMTPAppenderBase).  We verify that start() does
            // not re‑set the property when the field is null.
            appender.start(); // start again – should leave the property unchanged
            assertEquals("System property should remain unchanged when localhost is null",
                    host, System.getProperty("mail.smtp.localhost"));

        } finally {
            // Clean‑up: restore the original system property (or clear it)
            if (original != null) {
                System.setProperty("mail.smtp.localhost", original);
            } else {
                System.clearProperty("mail.smtp.localhost");
            }
        }
    }
}
