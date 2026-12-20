package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedCipherSuites_8_SBTest {

    @Test
    public void testGetIncludedCipherSuites() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the includedCipherSuites property should be null
        assertNull("Default includedCipherSuites should be null", config.getIncludedCipherSuites());

        // Define a sample comma‑separated list of cipher suites
        String expectedSuites = "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256,TLS_RSA_WITH_AES_256_CBC_SHA";

        // Set the property using the public setter
        config.setIncludedCipherSuites(expectedSuites);

        // Verify that the getter returns exactly what was set
        assertEquals("Getter should return the value set via setter", expectedSuites, config.getIncludedCipherSuites());
    }
}
