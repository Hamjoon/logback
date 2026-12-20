package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedCipherSuites_8_SBDTest {

    @Test
    public void testGetIncludedCipherSuites() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the included cipher suites should be null (no value set)
        assertNull("Expected includedCipherSuites to be null before any configuration", config.getIncludedCipherSuites());

        // Define a comma‑separated list of cipher suite names
        String expectedSuites = "TLS_DHE_RSA_WITH_AES_256_CBC_SHA,TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256";

        // Set the included cipher suites using the public setter
        config.setIncludedCipherSuites(expectedSuites);

        // Verify that the getter returns exactly what was set
        assertEquals("Getter should return the value supplied via the setter",
                expectedSuites, config.getIncludedCipherSuites());

        // Also verify that the getter works when an empty string is supplied
        config.setIncludedCipherSuites("");
        assertEquals("Getter should return an empty string when set to empty", "", config.getIncludedCipherSuites());
    }
}
