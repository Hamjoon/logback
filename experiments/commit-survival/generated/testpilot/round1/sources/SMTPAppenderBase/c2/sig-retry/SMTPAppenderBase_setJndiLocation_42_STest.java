package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setJndiLocation_42_STest {

    @Test
    public void testSetJndiLocation() throws Exception {
        // Create a real‑method mock of the abstract class so we can invoke the concrete method.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Access the private field that stores the JNDI location.
        Field jndiField = SMTPAppenderBase.class.getDeclaredField("jndiLocation");
        jndiField.setAccessible(true);

        // 1. Normal value with surrounding whitespace – the implementation stores it unchanged.
        String raw = "  java:comp/env/mailSession  ";
        appender.setJndiLocation(raw);
        assertEquals(raw, jndiField.get(appender));

        // 2. Value that is only whitespace – the implementation stores it unchanged (not null).
        String blanks = "   ";
        appender.setJndiLocation(blanks);
        assertEquals(blanks, jndiField.get(appender));

        // 3. Explicit null – should result in a null field.
        appender.setJndiLocation(null);
        assertNull(jndiField.get(appender));
    }
}
