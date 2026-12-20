package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_STest {

    @Test
    public void testIsNeedClientAuth() {
        // Create a fresh configuration – the default should be null (unspecified)
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        assertNull("When not set, isNeedClientAuth() should return null", cfg.isNeedClientAuth());

        // Explicitly enable client authentication
        cfg.setNeedClientAuth(Boolean.TRUE);
        assertEquals("When set to Boolean.TRUE, isNeedClientAuth() should return Boolean.TRUE",
                Boolean.TRUE, cfg.isNeedClientAuth());

        // Explicitly disable client authentication
        cfg.setNeedClientAuth(Boolean.FALSE);
        assertEquals("When set to Boolean.FALSE, isNeedClientAuth() should return Boolean.FALSE",
                Boolean.FALSE, cfg.isNeedClientAuth());

        // Reset to null to verify that the getter reflects the unset state again
        cfg.setNeedClientAuth(null);
        assertNull("After resetting to null, isNeedClientAuth() should return null", cfg.isNeedClientAuth());
    }
}
