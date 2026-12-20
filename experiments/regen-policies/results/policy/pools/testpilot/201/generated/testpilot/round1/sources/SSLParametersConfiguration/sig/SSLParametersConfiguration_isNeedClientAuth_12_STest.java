package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_STest {

    @Test
    public void testIsNeedClientAuth() {
        // Create a fresh configuration – the default should be null (unspecified)
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        assertNull("When not set, isNeedClientAuth() should return null", cfg.isNeedClientAuth());

        // Explicitly enable client authentication
        cfg.setNeedClientAuth("true");
        assertEquals("When set to \"true\", isNeedClientAuth() should return Boolean.TRUE",
                Boolean.TRUE, cfg.isNeedClientAuth());

        // Explicitly disable client authentication
        cfg.setNeedClientAuth("false");
        assertEquals("When set to \"false\", isNeedClientAuth() should return Boolean.FALSE",
                Boolean.FALSE, cfg.isNeedClientAuth());

        // Verify case‑insensitivity of the string value
        cfg.setNeedClientAuth("TrUe");
        assertEquals("String values should be parsed case‑insensitively",
                Boolean.TRUE, cfg.isNeedClientAuth());

        cfg.setNeedClientAuth("FaLsE");
        assertEquals("String values should be parsed case‑insensitively",
                Boolean.FALSE, cfg.isNeedClientAuth());
    }
}
