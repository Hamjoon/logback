package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_STest {

    @Test
    public void testIsWantClientAuth() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default value should be null (not set)
        assertNull("Default wantClientAuth should be null", cfg.isWantClientAuth());

        // set to true using a lower‑case string
        cfg.setWantClientAuth("true");
        assertEquals("wantClientAuth should be Boolean.TRUE after setting \"true\"",
                Boolean.TRUE, cfg.isWantClientAuth());

        // set to false using a lower‑case string
        cfg.setWantClientAuth("false");
        assertEquals("wantClientAuth should be Boolean.FALSE after setting \"false\"",
                Boolean.FALSE, cfg.isWantClientAuth());

        // case‑insensitive handling – mixed case should still be true
        cfg.setWantClientAuth("TrUe");
        assertTrue("wantClientAuth should be true for mixed‑case \"TrUe\"",
                Boolean.TRUE.equals(cfg.isWantClientAuth()));
    }
}
