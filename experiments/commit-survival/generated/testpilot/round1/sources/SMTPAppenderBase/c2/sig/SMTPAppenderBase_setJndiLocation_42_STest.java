package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setJndiLocation_42_STest {

    @Test
    public void testSetJndiLocation() throws Exception {
        // Create a real‑method mock of the abstract class so we can invoke the concrete method.
        SMTPAppenderBase<?> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Access the private field that stores the JNDI location.
        Field jndiField = SMTPAppenderBase.class.getDeclaredField("jndiLocation");
        jndiField.setAccessible(true);

        // 1. Normal value with surrounding whitespace – should be trimmed.
        String raw = "  java:comp/env/mailSession  ";
        appender.setJndiLocation(raw);
        assertEquals("java:comp/env/mailSession", jndiField.get(appender));

        // 2. Value that becomes empty after trimming – should be stored as null.
        appender.setJndiLocation("   ");
        assertNull(jndiField.get(appender));

        // 3. Explicit null – should also result in a null field.
        appender.setJndiLocation(null);
        assertNull(jndiField.get(appender));
    }
}
