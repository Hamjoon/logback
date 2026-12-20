package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_SBTest {

    @Test
    public void testGetExcludedCipherSuites() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the excluded cipher suites should be null (or empty depending on implementation)
        // We assert null because the getter returns the raw String field.
        assertNull("Default excludedCipherSuites should be null", config.getExcludedCipherSuites());

        // Define a sample comma‑separated list of cipher suites
        String expectedSuites = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";

        // Set the excluded cipher suites via the public setter
        config.setExcludedCipherSuites(expectedSuites);

        // Verify that the getter returns exactly what was set
        assertEquals("Getter should return the value set by the setter",
                     expectedSuites, config.getExcludedCipherSuites());
    }
}
