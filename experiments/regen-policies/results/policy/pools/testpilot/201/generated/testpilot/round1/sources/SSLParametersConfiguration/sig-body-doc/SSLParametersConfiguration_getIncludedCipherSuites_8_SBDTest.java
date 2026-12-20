package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedCipherSuites_8_SBDTest {

    @Test
    public void testGetIncludedCipherSuites() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no cipher suites are configured
        assertNull("Included cipher suites should be null before being set", config.getIncludedCipherSuites());

        // Define a comma‑separated list of cipher suites
        String expectedSuites = "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256,TLS_RSA_WITH_AES_256_CBC_SHA";

        // Set the included cipher suites
        config.setIncludedCipherSuites(expectedSuites);

        // Verify that the getter returns exactly what was set
        assertEquals("Getter should return the value that was set via the setter",
                expectedSuites, config.getIncludedCipherSuites());
    }
}
