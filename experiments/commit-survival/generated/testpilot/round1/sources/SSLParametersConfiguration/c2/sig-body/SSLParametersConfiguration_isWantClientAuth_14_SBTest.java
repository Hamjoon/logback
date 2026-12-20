package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_SBTest {

    @Test
    public void testIsWantClientAuth() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default value should be null
        assertNull("Default wantClientAuth should be null", cfg.isWantClientAuth());

        // set to true using the public setter (String based)
        cfg.setWantClientAuth("true");
        assertEquals("wantClientAuth should be Boolean.TRUE after setting \"true\"",
                Boolean.TRUE, cfg.isWantClientAuth());

        // set to false
        cfg.setWantClientAuth("false");
        assertEquals("wantClientAuth should be Boolean.FALSE after setting \"false\"",
                Boolean.FALSE, cfg.isWantClientAuth());

        // case‑insensitive handling
        cfg.setWantClientAuth("TrUe");
        assertEquals("wantClientAuth should be Boolean.TRUE for mixed‑case \"TrUe\"",
                Boolean.TRUE, cfg.isWantClientAuth());
    }
}
