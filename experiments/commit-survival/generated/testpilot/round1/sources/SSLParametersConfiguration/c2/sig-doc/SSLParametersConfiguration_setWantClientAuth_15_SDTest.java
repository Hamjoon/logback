package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setWantClientAuth_15_SDTest {

    @Test
    public void testSetWantClientAuth() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Initially the flag should be null (unspecified)
        assertNull("Initial wantClientAuth should be null", config.getWantClientAuth());

        // Set to TRUE and verify
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be TRUE after setting TRUE",
                Boolean.TRUE, config.getWantClientAuth());

        // Set to FALSE and verify
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be FALSE after setting FALSE",
                Boolean.FALSE, config.getWantClientAuth());

        // Reset to null and verify
        config.setWantClientAuth(null);
        assertNull("wantClientAuth should be null after resetting to null", config.getWantClientAuth());
    }
}
