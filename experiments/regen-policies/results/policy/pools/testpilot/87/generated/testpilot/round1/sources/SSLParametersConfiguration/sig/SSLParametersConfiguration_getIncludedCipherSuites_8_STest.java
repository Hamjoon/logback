package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedCipherSuites_8_STest {

    @Test
    public void testGetIncludedCipherSuites() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no cipher suites are configured, the getter should return null
        assertNull("Expected null when no included cipher suites are set", config.getIncludedCipherSuites());

        // Define a sample list of cipher suites (comma‑separated as the API expects)
        String sampleCipherSuites = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";

        // Set the included cipher suites using the public setter
        config.setIncludedCipherSuites(sampleCipherSuites);

        // The getter should now return exactly the string that was set
        assertEquals("Getter should return the value that was set via the setter",
                sampleCipherSuites, config.getIncludedCipherSuites());

        // Verify that the getter is insensitive to leading/trailing whitespace
        String spacedCipherSuites = "  TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256 , TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384  ";
        config.setIncludedCipherSuites(spacedCipherSuites);
        // The implementation stores the raw string, so the getter should return it unchanged
        assertEquals("Getter should preserve the raw string including whitespace",
                spacedCipherSuites, config.getIncludedCipherSuites());
    }
}
