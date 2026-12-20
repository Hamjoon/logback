package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_SBDTest {

    @Test
    public void testIsWantClientAuth() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the wantClientAuth flag should be null (unspecified)
        assertNull("Default wantClientAuth should be null", config.isWantClientAuth());

        // Set the flag to true using the public setter (Boolean based)
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be TRUE after setting Boolean.TRUE",
                Boolean.TRUE, config.isWantClientAuth());

        // Set the flag to false and verify the change
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be FALSE after setting Boolean.FALSE",
                Boolean.FALSE, config.isWantClientAuth());
    }
}
