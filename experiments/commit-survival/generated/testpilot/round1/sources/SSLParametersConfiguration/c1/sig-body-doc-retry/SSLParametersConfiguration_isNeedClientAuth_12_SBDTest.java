package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_SBDTest {

    @Test
    public void testIsNeedClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the flag should be null (unspecified)
        assertNull("Default needClientAuth should be null", config.isNeedClientAuth());

        // When set to Boolean.TRUE the method must return Boolean.TRUE
        config.setNeedClientAuth(Boolean.TRUE);
        assertEquals("needClientAuth should be true after setting Boolean.TRUE",
                Boolean.TRUE, config.isNeedClientAuth());

        // When set to Boolean.FALSE the method must return Boolean.FALSE
        config.setNeedClientAuth(Boolean.FALSE);
        assertEquals("needClientAuth should be false after setting Boolean.FALSE",
                Boolean.FALSE, config.isNeedClientAuth());
    }
}
