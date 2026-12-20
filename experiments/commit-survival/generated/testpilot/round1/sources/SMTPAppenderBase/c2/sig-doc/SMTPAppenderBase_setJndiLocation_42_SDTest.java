package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setJndiLocation_42_SDTest {

    @Test
    public void testSetJndiLocation() throws Exception {
        // Create a real‑method mock of the abstract class so that concrete methods (like setJndiLocation)
        // are executed while abstract methods are left as no‑ops.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. Set a non‑null JNDI location and verify the internal field is updated.
        String customLocation = "java:global/mail/CustomSession";
        appender.setJndiLocation(customLocation);

        Field jndiField = SMTPAppenderBase.class.getDeclaredField("jndiLocation");
        jndiField.setAccessible(true);
        String storedLocation = (String) jndiField.get(appender);
        assertEquals("The JNDI location should be stored exactly as supplied", customLocation, storedLocation);

        // 2. Set a null value and verify the field becomes null (the implementation treats null as null).
        appender.setJndiLocation(null);
        storedLocation = (String) jndiField.get(appender);
        assertNull("Setting a null JNDI location should result in a null field value", storedLocation);
    }
}
