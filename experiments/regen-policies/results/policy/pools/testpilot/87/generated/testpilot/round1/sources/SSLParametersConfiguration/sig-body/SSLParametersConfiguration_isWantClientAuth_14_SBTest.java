package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_SBTest {

    @Test
    public void testIsWantClientAuth() {
        // Create a fresh configuration instance
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // By default the wantClientAuth flag should be null (unspecified)
        assertNull("Default wantClientAuth should be null", cfg.isWantClientAuth());

        // Set the flag to true using the string setter and verify the getter returns Boolean.TRUE
        cfg.setWantClientAuth("true");
        assertEquals("wantClientAuth should be TRUE after setting \"true\"",
                Boolean.TRUE, cfg.isWantClientAuth());

        // Set the flag to false using the string setter and verify the getter returns Boolean.FALSE
        cfg.setWantClientAuth("false");
        assertEquals("wantClientAuth should be FALSE after setting \"false\"",
                Boolean.FALSE, cfg.isWantClientAuth());

        // Verify that the setter is case‑insensitive (e.g., mixed case)
        cfg.setWantClientAuth("TrUe");
        assertEquals("wantClientAuth should be TRUE after setting mixed‑case \"TrUe\"",
                Boolean.TRUE, cfg.isWantClientAuth());
    }
}
