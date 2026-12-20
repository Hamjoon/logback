package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setNeedClientAuth_13_STest {

    @Test
    public void testSetNeedClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Initially the value should be null
        assertNull("Initial needClientAuth should be null", config.getNeedClientAuth());

        // Set to true and verify
        config.setNeedClientAuth(Boolean.TRUE);
        assertEquals("needClientAuth should be TRUE after setting TRUE", Boolean.TRUE, config.getNeedClientAuth());

        // Set to false and verify
        config.setNeedClientAuth(Boolean.FALSE);
        assertEquals("needClientAuth should be FALSE after setting FALSE", Boolean.FALSE, config.getNeedClientAuth());

        // Set to null and verify it resets to null
        config.setNeedClientAuth(null);
        assertNull("needClientAuth should be null after setting null", config.getNeedClientAuth());
    }
}
