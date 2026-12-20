package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#getSMTPHost()}.
 */
public class SMTPAppenderBase_getSMTPHost_15_SDTest {

    @Test
    public void testGetSMTPHost() throws Exception {
        // Create a real‑method mock of the abstract class so we can invoke the concrete getter.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // By default the host should be null (no value has been configured).
        assertNull("Default SMTP host should be null", appender.getSMTPHost());

        // Use reflection to set the private field that backs the getter.
        Field hostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        hostField.setAccessible(true);
        String expectedHost = "mail.example.com";
        hostField.set(appender, expectedHost);

        // The getter must now return the value we injected.
        assertEquals("Getter should return the value set via reflection",
                expectedHost, appender.getSMTPHost());
    }
}
