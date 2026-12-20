package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setNeedClientAuth_13_SBTest {

    @Test
    public void testSetNeedClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // default value should be null
        assertNull("Initial needClientAuth should be null", config.getNeedClientAuth());

        // set to true and verify
        config.setNeedClientAuth(Boolean.TRUE);
        assertNotNull("needClientAuth should not be null after setting true", config.getNeedClientAuth());
        assertTrue("needClientAuth should be true after setting Boolean.TRUE", config.getNeedClientAuth());

        // set to false and verify
        config.setNeedClientAuth(Boolean.FALSE);
        assertNotNull("needClientAuth should not be null after setting false", config.getNeedClientAuth());
        assertFalse("needClientAuth should be false after setting Boolean.FALSE", config.getNeedClientAuth());

        // set back to null and verify
        config.setNeedClientAuth(null);
        assertNull("needClientAuth should be null after setting null", config.getNeedClientAuth());
    }
}
