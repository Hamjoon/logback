package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_SBDTest {

    @Test
    public void testGetExcludedCipherSuites() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no cipher suites are excluded.
        assertNull("Expected excludedCipherSuites to be null before any configuration", config.getExcludedCipherSuites());

        // Define a comma‑separated list of cipher suites to exclude.
        String expected = "TLS_DHE_RSA_WITH_AES_256_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA";

        // Apply the configuration via the public setter.
        config.setExcludedCipherSuites(expected);

        // Verify that the getter returns exactly what was set.
        assertEquals("Getter should return the value supplied to the setter", expected, config.getExcludedCipherSuites());

        // Setting an empty string should be reflected as an empty string (not null).
        config.setExcludedCipherSuites("");
        assertEquals("Getter should return an empty string when set to empty", "", config.getExcludedCipherSuites());
    }
}
