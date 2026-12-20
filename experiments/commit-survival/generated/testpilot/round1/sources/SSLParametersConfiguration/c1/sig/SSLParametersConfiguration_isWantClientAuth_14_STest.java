package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_STest {

    @Test
    public void testIsWantClientAuth() {
        // default value should be null (not set)
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        assertNull("Default wantClientAuth should be null", cfg.isWantClientAuth());

        // set to true via the String setter and verify
        cfg.setWantClientAuth("true");
        assertEquals("wantClientAuth should be Boolean.TRUE after setting \"true\"",
                Boolean.TRUE, cfg.isWantClientAuth());

        // set to false via the String setter and verify
        cfg.setWantClientAuth("false");
        assertEquals("wantClientAuth should be Boolean.FALSE after setting \"false\"",
                Boolean.FALSE, cfg.isWantClientAuth());

        // also verify that non‑boolean strings are treated as false (OptionHelper defaults to false)
        cfg.setWantClientAuth("invalid");
        assertEquals("Non‑boolean value should be interpreted as Boolean.FALSE",
                Boolean.FALSE, cfg.isWantClientAuth());
    }
}
