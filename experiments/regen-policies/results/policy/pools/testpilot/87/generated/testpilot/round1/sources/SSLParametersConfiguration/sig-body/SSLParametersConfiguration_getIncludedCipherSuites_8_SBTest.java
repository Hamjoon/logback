package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedCipherSuites_8_SBTest {

    @Test
    public void testGetIncludedCipherSuites() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no cipher suites are configured
        assertNull("Expected includedCipherSuites to be null before any configuration", config.getIncludedCipherSuites());

        // Define a sample list of cipher suites
        String expectedSuites = "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384";

        // Apply the configuration via the public setter
        config.setIncludedCipherSuites(expectedSuites);

        // Verify that the getter returns exactly what was set
        assertEquals("Getter should return the value supplied to the setter", expectedSuites, config.getIncludedCipherSuites());
    }
}
