package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setWantClientAuth_15_SBTest {

    @Test
    public void testSetWantClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // initial state should be null
        assertNull("Initial wantClientAuth should be null", config.getWantClientAuth());

        // set to true and verify
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be TRUE after setting TRUE", Boolean.TRUE, config.getWantClientAuth());

        // set to false and verify
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be FALSE after setting FALSE", Boolean.FALSE, config.getWantClientAuth());

        // set back to null and verify
        config.setWantClientAuth(null);
        assertNull("wantClientAuth should be null after setting null", config.getWantClientAuth());
    }
}
