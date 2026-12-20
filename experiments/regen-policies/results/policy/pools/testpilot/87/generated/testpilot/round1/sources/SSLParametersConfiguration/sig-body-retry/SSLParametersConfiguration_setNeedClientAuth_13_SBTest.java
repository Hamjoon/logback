package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setNeedClientAuth_13_SBTest {

    @Test
    public void testSetNeedClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Test setting to true
        config.setNeedClientAuth(Boolean.TRUE);
        assertEquals("needClientAuth should be TRUE after setting TRUE",
                Boolean.TRUE, config.isNeedClientAuth());

        // Test setting to false
        config.setNeedClientAuth(Boolean.FALSE);
        assertEquals("needClientAuth should be FALSE after setting FALSE",
                Boolean.FALSE, config.isNeedClientAuth());

        // Test setting to null (should retain null)
        config.setNeedClientAuth(null);
        assertNull("needClientAuth should be null after setting null",
                config.isNeedClientAuth());
    }
}
