package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_SDTest {

    @Test
    public void testIsWantClientAuth() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default state – not configured
        assertNull("Default wantClientAuth should be null", cfg.isWantClientAuth());

        // explicit true (lower‑case)
        cfg.setWantClientAuth("true");
        assertEquals("wantClientAuth should be TRUE after setting \"true\"", Boolean.TRUE, cfg.isWantClientAuth());

        // explicit false (lower‑case)
        cfg.setWantClientAuth("false");
        assertEquals("wantClientAuth should be FALSE after setting \"false\"", Boolean.FALSE, cfg.isWantClientAuth());

        // case‑insensitive true
        cfg.setWantClientAuth("TrUe");
        assertEquals("wantClientAuth should be TRUE after setting mixed‑case \"TrUe\"", Boolean.TRUE, cfg.isWantClientAuth());

        // invalid value – should reset to null (OptionHelper returns null for unrecognised values)
        cfg.setWantClientAuth("invalid-value");
        assertNull("wantClientAuth should be null after setting an invalid value", cfg.isWantClientAuth());
    }
}
