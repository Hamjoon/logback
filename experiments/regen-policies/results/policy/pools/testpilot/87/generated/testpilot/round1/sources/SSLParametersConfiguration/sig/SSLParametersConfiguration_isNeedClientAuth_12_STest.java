package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_STest {

    @Test
    public void testIsNeedClientAuth() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the need‑client‑auth flag should be null (unspecified)
        assertNull("Default needClientAuth should be null", config.isNeedClientAuth());

        // Set the flag to true using the string based setter and verify
        config.setNeedClientAuth("true");
        assertEquals("needClientAuth should be Boolean.TRUE after setting \"true\"",
                Boolean.TRUE, config.isNeedClientAuth());

        // Set the flag to false and verify the change
        config.setNeedClientAuth("false");
        assertEquals("needClientAuth should be Boolean.FALSE after setting \"false\"",
                Boolean.FALSE, config.isNeedClientAuth());
    }
}
