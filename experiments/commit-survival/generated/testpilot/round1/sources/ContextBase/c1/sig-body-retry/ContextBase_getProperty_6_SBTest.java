package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getProperty_6_SBTest {

    @Test
    public void testGetProperty() {
        // Create a ContextBase with a stubbed hostname method
        ContextBase context = new ContextBase() {
            @Override
            public String getHostname() {
                // Stubbed hostname value
                return "myHost";
            }
        };

        // Set the context name
        context.setName("myContext");

        // Put a regular property into the map
        context.putProperty("myKey", "myValue");

        // 1. Special key: context name
        assertEquals("myContext", context.getProperty("contextName"));

        // 2. Special key: hostname (exact case)
        assertEquals("myHost", context.getProperty("HOSTNAME"));
        // 2b. Hostname key is case‑insensitive
        assertEquals("myHost", context.getProperty("hostname"));

        // 3. Regular property
        assertEquals("myValue", context.getProperty("myKey"));

        // 4. Unknown key should return null
        assertNull(context.getProperty("nonExistingKey"));
    }
}
