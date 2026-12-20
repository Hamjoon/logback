package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_putProperty_4_SBTest {

    // The ContextBase implementation used in this project does not expose a
    // HOSTNAME_KEY constant, but the semantics are defined for the literal
    // "HOSTNAME".  We therefore use the literal directly.
    private static final String HOSTNAME_KEY = "HOSTNAME";

    @Test
    public void testPutProperty() {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // --------------------------------------------------------------------
        // 1. Normal property insertion (non‑HOSTNAME key)
        // --------------------------------------------------------------------
        String normalKey = "myKey";
        String normalVal = "myValue";
        context.putProperty(normalKey, normalVal);

        // The property should be stored and retrievable via getProperty()
        assertEquals("Normal property should be stored correctly",
                normalVal, context.getProperty(normalKey));

        // --------------------------------------------------------------------
        // 2. HOSTNAME handling – case‑insensitive key, non‑null value
        // --------------------------------------------------------------------
        String hostnameVal = "myHost.example.com";

        // Use a different case to verify case‑insensitivity
        context.putProperty(HOSTNAME_KEY.toLowerCase(), hostnameVal);

        // The value should be stored under the canonical HOSTNAME key
        assertEquals("HOSTNAME property should be stored with the provided value",
                hostnameVal, context.getProperty(HOSTNAME_KEY));

        // --------------------------------------------------------------------
        // 3. HOSTNAME handling – null value (fallback to local host name)
        // --------------------------------------------------------------------
        // Clear the previous HOSTNAME entry by supplying null
        context.putProperty(HOSTNAME_KEY, null);

        // When a null value is supplied, ContextBase falls back to the
        // system's host name (NetworkAddressUtil.getLocalHostName()).
        // We cannot predict the exact host name in a CI environment,
        // but we can assert that the property is now non‑null.
        String resolvedHost = context.getProperty(HOSTNAME_KEY);
        assertNotNull("When null is supplied, HOSTNAME should be resolved to a non‑null value",
                resolvedHost);
    }
}
