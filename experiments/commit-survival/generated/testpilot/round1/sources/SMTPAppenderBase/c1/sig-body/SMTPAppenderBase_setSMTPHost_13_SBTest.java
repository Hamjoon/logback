package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link SMTPAppenderBase#setSMTPHost(String)}.
 * The test creates a minimal concrete subclass of {@link SMTPAppenderBase}
 * (the class is abstract) and verifies that the supplied host string is
 * correctly stored in the internal {@code smtpHost} field.
 */
public class SMTPAppenderBase_setSMTPHost_13_SBTest {

    @Test
    public void testSetSMTPHost() throws Exception {
        // Create a minimal concrete instance of the abstract class.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            public void start() {
                // no‑op for testing
            }

            @Override
            public void stop() {
                // no‑op for testing
            }
        };

        // ---- Positive case: set a non‑null host ----
        String host = "mail.example.com";
        appender.setSMTPHost(host);

        // Verify via reflection that the internal field was updated.
        Field smtpHostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        smtpHostField.setAccessible(true);
        Object stored = smtpHostField.get(appender);
        assertEquals("The smtpHost field should contain the value passed to setSMTPHost",
                     host, stored);

        // ---- Edge case: set a null host ----
        appender.setSMTPHost(null);
        Object storedAfterNull = smtpHostField.get(appender);
        assertNull("Setting a null host should result in a null smtpHost field", storedAfterNull);
    }
}
