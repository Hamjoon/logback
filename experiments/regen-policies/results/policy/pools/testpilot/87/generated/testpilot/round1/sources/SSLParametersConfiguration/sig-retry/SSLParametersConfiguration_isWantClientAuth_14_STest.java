package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_STest {

    @Test
    public void testIsWantClientAuth() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default value should be null (not set)
        assertNull("Default wantClientAuth should be null", cfg.isWantClientAuth());

        // set to true using Boolean
        cfg.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be Boolean.TRUE after setting Boolean.TRUE",
                Boolean.TRUE, cfg.isWantClientAuth());

        // set to false using Boolean
        cfg.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be Boolean.FALSE after setting Boolean.FALSE",
                Boolean.FALSE, cfg.isWantClientAuth());

        // reset to null
        cfg.setWantClientAuth(null);
        assertNull("wantClientAuth should be null after resetting to null", cfg.isWantClientAuth());
    }
}
