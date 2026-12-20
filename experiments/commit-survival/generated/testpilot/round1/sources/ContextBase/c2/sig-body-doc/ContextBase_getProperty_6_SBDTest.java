package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getProperty_6_SBDTest {

    @Test
    public void testGetProperty() {
        // Arrange: create a ContextBase and configure it
        ContextBase context = new ContextBase();
        context.setName("myContext");
        context.putProperty("myKey", "myValue");

        // Act & Assert: special key CONTEXT_NAME returns the context name
        assertEquals("myContext", context.getProperty(ContextBase.CONTEXT_NAME_KEY));

        // Act & Assert: special key HOSTNAME returns a non‑null, non‑empty hostname
        String hostname = context.getProperty(ContextBase.HOSTNAME_KEY);
        assertNotNull("Hostname should not be null", hostname);
        assertFalse("Hostname should not be empty", hostname.isEmpty());

        // Act & Assert: a regular property returns the stored value
        assertEquals("myValue", context.getProperty("myKey"));

        // Act & Assert: an unknown key returns null
        assertNull(context.getProperty("nonExistentKey"));
    }
}
