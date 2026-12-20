package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_SDTest {

    @Test
    public void testIsNeedClientAuth() {
        // Create a fresh configuration instance
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // By default the flag should be null (i.e., not configured)
        assertNull("Default needClientAuth should be null", cfg.isNeedClientAuth());

        // Set the flag to true using the String setter and verify
        cfg.setNeedClientAuth("true");
        assertEquals("needClientAuth should be TRUE after setting \"true\"",
                Boolean.TRUE, cfg.isNeedClientAuth());

        // Set the flag to false and verify
        cfg.setNeedClientAuth("false");
        assertEquals("needClientAuth should be FALSE after setting \"false\"",
                Boolean.FALSE, cfg.isNeedClientAuth());

        // Verify case‑insensitivity of the setter
        cfg.setNeedClientAuth("TrUe");
        assertEquals("needClientAuth should be TRUE after setting mixed‑case \"TrUe\"",
                Boolean.TRUE, cfg.isNeedClientAuth());
    }
}
