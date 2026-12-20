package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setLocalhost_22_SBTest {

    @Test
    public void testSetLocalhost() throws Exception {
        // Create a real‑method mock of the abstract class so we can invoke the concrete method.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Access the private 'localhost' field via reflection.
        Field localhostField = SMTPAppenderBase.class.getDeclaredField("localhost");
        localhostField.setAccessible(true);

        // Initially the field should be null.
        assertNull("Initial localhost should be null", localhostField.get(appender));

        // Set a non‑null value and verify it is stored.
        String host1 = "mail.example.com";
        appender.setLocalhost(host1);
        assertEquals("localhost should be set to the provided value", host1, localhostField.get(appender));

        // Set null and verify the field is cleared.
        appender.setLocalhost(null);
        assertNull("localhost should be null after setting null", localhostField.get(appender));
    }
}
