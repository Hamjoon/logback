package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_STest {

    @Test
    public void testGetExcludedCipherSuites() {
        // Create a fresh configuration – no excluded cipher suites have been set yet.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // The default should be null (no configuration performed).
        assertNull("Expected null when no excluded cipher suites are configured", config.getExcludedCipherSuites());

        // Define a comma‑separated list with surrounding whitespace.
        String cipherList = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";

        // Apply the configuration.
        config.setExcludedCipherSuites(cipherList);

        // Expected result – the whitespace around each token must be trimmed.
        String[] expected = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };

        // Verify that the getter returns the correctly parsed array.
        assertArrayEquals("The excluded cipher suites were not parsed as expected", expected, config.getExcludedCipherSuites());
    }
}
