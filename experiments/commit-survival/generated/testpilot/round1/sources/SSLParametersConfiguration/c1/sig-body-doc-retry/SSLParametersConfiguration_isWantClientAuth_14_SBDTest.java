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

        // set to true via the Boolean setter
        cfg.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be Boolean.TRUE after setting Boolean.TRUE",
                Boolean.TRUE, cfg.isWantClientAuth());

        // set to false via the Boolean setter
        cfg.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be Boolean.FALSE after setting Boolean.FALSE",
                Boolean.FALSE, cfg.isWantClientAuth());

        // set to an invalid value – using null to represent an undefined/invalid state
        cfg.setWantClientAuth(null);
        assertNull("wantClientAuth should be null after setting null (invalid value)", cfg.isWantClientAuth());
    }
}
