package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedCipherSuites_8_SDTest {

    @Test
    public void testGetIncludedCipherSuites() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. By default no cipher suites are configured – the getter should return null.
        assertNull("Expected null when no included cipher suites have been set", config.getIncludedCipherSuites());

        // 2. Set a simple comma‑separated list and verify the getter returns exactly what was set.
        String suites = "TLS_DHE_RSA_WITH_AES_256_CBC_SHA,TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256";
        config.setIncludedCipherSuites(suites);
        assertEquals("Getter should return the value that was set via setIncludedCipherSuites",
                     suites, config.getIncludedCipherSuites());

        // 3. Verify that whitespace is preserved (the implementation stores the raw string).
        String suitesWithSpaces = " TLS_DHE_RSA_WITH_AES_256_CBC_SHA , TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256 ";
        config.setIncludedCipherSuites(suitesWithSpaces);
        assertEquals("Getter should return the raw string including any surrounding whitespace",
                     suitesWithSpaces, config.getIncludedCipherSuites());
    }
}
