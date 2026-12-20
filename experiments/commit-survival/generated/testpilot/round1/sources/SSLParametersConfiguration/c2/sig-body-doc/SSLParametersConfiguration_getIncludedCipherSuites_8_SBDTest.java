package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedCipherSuites_8_SBDTest {

    @Test
    public void testGetIncludedCipherSuites() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. By default no cipher suites are configured.
        assertNull("Default includedCipherSuites should be null", config.getIncludedCipherSuites());

        // 2. Setting a single cipher suite should be reflected by the getter.
        String singleSuite = "TLS_DHE_RSA_WITH_AES_256_CBC_SHA";
        config.setIncludedCipherSuites(singleSuite);
        assertEquals("Getter should return the value set via setter (single suite)",
                singleSuite, config.getIncludedCipherSuites());

        // 3. Setting multiple cipher suites (including spaces) should be returned unchanged.
        String multipleSuites = "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setIncludedCipherSuites(multipleSuites);
        assertEquals("Getter should preserve the exact string set (multiple suites)",
                multipleSuites, config.getIncludedCipherSuites());

        // 4. Setting an empty string should be returned as an empty string, not null.
        config.setIncludedCipherSuites("");
        assertEquals("Empty string should be returned as empty", "", config.getIncludedCipherSuites());
    }
}
