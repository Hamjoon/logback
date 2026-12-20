package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_SBDTest {

    @Test
    public void testIsNeedClientAuth() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the needClientAuth flag should be null (unset)
        assertNull("Default needClientAuth should be null", config.isNeedClientAuth());

        // Set the flag to true using the string setter and verify the Boolean result
        config.setNeedClientAuth("true");
        assertEquals("needClientAuth should be Boolean.TRUE after setting \"true\"",
                Boolean.TRUE, config.isNeedClientAuth());

        // Set the flag to false and verify the Boolean result
        config.setNeedClientAuth("false");
        assertEquals("needClientAuth should be Boolean.FALSE after setting \"false\"",
                Boolean.FALSE, config.isNeedClientAuth());
    }
}
