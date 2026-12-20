package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_SBDTest {

    @Test
    public void testIsWantClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // default value should be null
        assertNull("Default wantClientAuth should be null", config.isWantClientAuth());

        // set to true and verify
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be Boolean.TRUE after setting true",
                Boolean.TRUE, config.isWantClientAuth());

        // set to false and verify
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be Boolean.FALSE after setting false",
                Boolean.FALSE, config.isWantClientAuth());

        // setting null should reset to null
        config.setWantClientAuth(null);
        assertNull("wantClientAuth should be null after setting null", config.isWantClientAuth());
    }
}
