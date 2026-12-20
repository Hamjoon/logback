package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getProperty_7_SBDTest {

    @Test
    public void testGetProperty() {
        // Arrange: create a ContextBase and configure it
        ContextBase context = new ContextBase();
        context.setName("myContext");
        context.putProperty("myKey", "myValue");

        // Act & Assert: normal property retrieval
        assertEquals("myValue", context.getProperty("myKey"));

        // Act & Assert: special key CONTEXT_NAME returns the context name
        assertEquals("myContext", context.getProperty(ContextBase.CONTEXT_NAME_KEY));
        // The literal string is also accepted (the constant's value is "CONTEXT_NAME")
        assertEquals("myContext", context.getProperty("CONTEXT_NAME"));

        // Act & Assert: HOSTNAME key (case‑insensitive) returns a non‑null, non‑empty hostname
        String hostnameUpper = context.getProperty(ContextBase.HOSTNAME_KEY);
        String hostnameLower = context.getProperty("hostname");
        assertNotNull("Hostname should not be null", hostnameUpper);
        assertFalse("Hostname should not be empty", hostnameUpper.isEmpty());
        // The two calls must return the same value
        assertEquals(hostnameUpper, hostnameLower);

        // Act & Assert: unknown key returns null
        assertNull(context.getProperty("nonexistent.key"));
    }
}
