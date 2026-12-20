package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_SDTest {

    @Test
    public void testIsWantClientAuth() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default state – not configured
        assertNull("Default wantClientAuth should be null", cfg.isWantClientAuth());

        // explicit true
        cfg.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be TRUE after setting Boolean.TRUE",
                Boolean.TRUE, cfg.isWantClientAuth());

        // explicit false
        cfg.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be FALSE after setting Boolean.FALSE",
                Boolean.FALSE, cfg.isWantClientAuth());

        // reset to null (simulating an invalid or cleared value)
        cfg.setWantClientAuth(null);
        assertNull("wantClientAuth should be null after resetting to null", cfg.isWantClientAuth());
    }
}
