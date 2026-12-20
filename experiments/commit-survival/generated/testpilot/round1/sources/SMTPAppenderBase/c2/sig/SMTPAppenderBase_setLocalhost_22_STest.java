package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setLocalhost(String)}.
 */
public class SMTPAppenderBase_setLocalhost_22_STest {

    @Test
    public void testSetLocalhost() throws Exception {
        // Create a real‑method mock of the abstract class. The mock will invoke the
        // actual implementation of setLocalhost while we do not need to provide
        // concrete implementations for the other abstract members.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Access the private 'localhost' field via reflection.
        Field localhostField = SMTPAppenderBase.class.getDeclaredField("localhost");
        localhostField.setAccessible(true);

        // Initially the field should be null.
        assertNull("Initial localhost should be null", localhostField.get(appender));

        // Set a non‑null value and verify that the field is updated.
        String hostName = "mail.example.com";
        appender.setLocalhost(hostName);
        assertEquals("localhost should be set to the provided value", hostName,
                localhostField.get(appender));

        // Set a null value and verify that the field becomes null again.
        appender.setLocalhost(null);
        assertNull("localhost should be null after setting null", localhostField.get(appender));
    }
}
