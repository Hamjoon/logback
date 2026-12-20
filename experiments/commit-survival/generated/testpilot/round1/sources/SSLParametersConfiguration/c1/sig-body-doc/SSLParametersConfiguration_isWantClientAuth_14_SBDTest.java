package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_SBDTest {

    @Test
    public void testIsWantClientAuth() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default state – no value set
        assertNull("Default wantClientAuth should be null", cfg.isWantClientAuth());

        // set to true via the string setter
        cfg.setWantClientAuth("true");
        assertEquals("wantClientAuth should be Boolean.TRUE after setting \"true\"",
                Boolean.TRUE, cfg.isWantClientAuth());

        // set to false via the string setter
        cfg.setWantClientAuth("false");
        assertEquals("wantClientAuth should be Boolean.FALSE after setting \"false\"",
                Boolean.FALSE, cfg.isWantClientAuth());

        // set to an invalid value – should result in null
        cfg.setWantClientAuth("invalid");
        assertNull("wantClientAuth should be null after setting an invalid value", cfg.isWantClientAuth());
    }
}
