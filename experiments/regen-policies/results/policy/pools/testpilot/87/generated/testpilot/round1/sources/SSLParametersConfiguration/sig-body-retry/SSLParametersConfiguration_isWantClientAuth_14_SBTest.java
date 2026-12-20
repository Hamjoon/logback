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

        // Set the flag to true using the Boolean setter and verify the getter returns Boolean.TRUE
        cfg.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be TRUE after setting Boolean.TRUE",
                Boolean.TRUE, cfg.isWantClientAuth());

        // Set the flag to false using the Boolean setter and verify the getter returns Boolean.FALSE
        cfg.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be FALSE after setting Boolean.FALSE",
                Boolean.FALSE, cfg.isWantClientAuth());

        // Verify that the getter still returns the last set value (true) when we set it again
        cfg.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be TRUE after setting Boolean.TRUE again",
                Boolean.TRUE, cfg.isWantClientAuth());
    }
}
