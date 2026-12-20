package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_SBDTest {

    @Test
    public void testIsNeedClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Default value should be null (no explicit configuration)
        assertNull("Default needClientAuth should be null", config.isNeedClientAuth());

        // 2. When set to Boolean.TRUE, the getter must return Boolean.TRUE
        config.setNeedClientAuth(Boolean.TRUE);
        assertEquals("needClientAuth should be TRUE after setting Boolean.TRUE",
                Boolean.TRUE, config.isNeedClientAuth());

        // 3. When set to Boolean.FALSE, the getter must return Boolean.FALSE
        config.setNeedClientAuth(Boolean.FALSE);
        assertEquals("needClientAuth should be FALSE after setting Boolean.FALSE",
                Boolean.FALSE, config.isNeedClientAuth());
    }
}
