package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ContextBase#getProperty(String)}.
 */
public class ContextBase_getProperty_6_SBTest {

    @Test
    public void testGetProperty() {
        // ------------------------------------------------------------
        // 1. Context name handling (CONTEXT_NAME_KEY)
        // ------------------------------------------------------------
        ContextBase ctx = new ContextBase();
        ctx.setName("myContextName");
        String nameResult = ctx.getProperty(CoreConstants.CONTEXT_NAME_KEY);
        assertEquals("The property for CONTEXT_NAME_KEY should return the context name",
                     "myContextName", nameResult);

        // ------------------------------------------------------------
        // 2. Hostname handling (HOSTNAME_KEY, case‑insensitive)
        // ------------------------------------------------------------
        // Retrieve the hostname via the public API; we cannot set it directly
        // because the underlying field is no longer accessible via reflection.
        String hostResultUpper = ctx.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull("Hostname should be non‑null for HOSTNAME_KEY", hostResultUpper);

        // Lower‑case key (case‑insensitive check)
        String hostResultLower = ctx.getProperty("hostname");
        assertEquals("Hostname lookup should be case‑insensitive",
                     hostResultUpper, hostResultLower);

        // ------------------------------------------------------------
        // 3. Arbitrary property handling (propertyMap)
        // ------------------------------------------------------------
        ctx.putProperty("custom.key", "customValue");
        String customResult = ctx.getProperty("custom.key");
        assertEquals("Custom property should be retrieved from the internal map",
                     "customValue", customResult);

        // Unknown key should yield null
        assertNull("Unknown property key should return null", ctx.getProperty("non.existent"));
    }
}
