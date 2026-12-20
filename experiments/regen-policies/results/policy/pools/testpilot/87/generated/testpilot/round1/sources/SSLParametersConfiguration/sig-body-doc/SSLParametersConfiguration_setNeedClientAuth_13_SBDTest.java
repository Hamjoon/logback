package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setNeedClientAuth_13_SBDTest {

    @Test
    public void testSetNeedClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // initial state should be null (unspecified)
        assertNull("Initial needClientAuth should be null", config.getNeedClientAuth());

        // set to true and verify
        config.setNeedClientAuth(Boolean.TRUE);
        assertEquals("needClientAuth should be TRUE after setting TRUE", Boolean.TRUE, config.getNeedClientAuth());

        // set to false and verify
        config.setNeedClientAuth(Boolean.FALSE);
        assertEquals("needClientAuth should be FALSE after setting FALSE", Boolean.FALSE, config.getNeedClientAuth());

        // set back to null and verify
        config.setNeedClientAuth(null);
        assertNull("needClientAuth should be null after setting null", config.getNeedClientAuth());
    }
}
