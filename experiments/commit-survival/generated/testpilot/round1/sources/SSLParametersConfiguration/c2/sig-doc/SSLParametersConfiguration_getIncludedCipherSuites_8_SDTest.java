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
        assertNull("Default included cipher suites should be null", config.getIncludedCipherSuites());

        // 2. After setting a non‑empty, comma‑separated list the getter must return exactly that string.
        String suites = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setIncludedCipherSuites(suites);
        assertEquals("Getter should return the value set via setter", suites, config.getIncludedCipherSuites());

        // 3. Setting an empty string should be reflected unchanged by the getter.
        config.setIncludedCipherSuites("");
        assertEquals("Getter should return an empty string when set to empty", "", config.getIncludedCipherSuites());
    }
}
