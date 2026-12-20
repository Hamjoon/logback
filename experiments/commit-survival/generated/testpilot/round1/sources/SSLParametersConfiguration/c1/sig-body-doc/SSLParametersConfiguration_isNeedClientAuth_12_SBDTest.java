package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_SBDTest {

    @Test
    public void testIsNeedClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the flag should be null (unspecified)
        assertNull("Default needClientAuth should be null", config.isNeedClientAuth());

        // When set to the string "true" the method must return Boolean.TRUE
        config.setNeedClientAuth("true");
        assertEquals("needClientAuth should be true after setting \"true\"",
                Boolean.TRUE, config.isNeedClientAuth());

        // When set to the string "false" the method must return Boolean.FALSE
        config.setNeedClientAuth("false");
        assertEquals("needClientAuth should be false after setting \"false\"",
                Boolean.FALSE, config.isNeedClientAuth());
    }
}
