package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_SBTest {

    @Test
    public void testIsWantClientAuth() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default value should be null
        assertNull("Default wantClientAuth should be null", cfg.isWantClientAuth());

        // set to true using the Boolean based setter
        cfg.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be Boolean.TRUE after setting Boolean.TRUE",
                Boolean.TRUE, cfg.isWantClientAuth());

        // set to false
        cfg.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be Boolean.FALSE after setting Boolean.FALSE",
                Boolean.FALSE, cfg.isWantClientAuth());

        // repeat setting to true to ensure the setter works repeatedly
        cfg.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be Boolean.TRUE after setting Boolean.TRUE again",
                Boolean.TRUE, cfg.isWantClientAuth());
    }
}
