package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_SBDTest {

    @Test
    public void testGetExcludedCipherSuites() {
        // Create a fresh configuration instance
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // By default no excluded cipher suites have been configured
        assertNull("Default excludedCipherSuites should be null", cfg.getExcludedCipherSuites());

        // Define a comma‑separated list of cipher suite names (including spaces to test trimming)
        String cipherList = "TLS_RSA_WITH_AES_128_CBC_SHA , TLS_RSA_WITH_AES_256_CBC_SHA";

        // Apply the configuration
        cfg.setExcludedCipherSuites(cipherList);

        // The getter should return exactly the string that was set (spaces are preserved as the
        // configuration stores the raw value; any trimming/validation is performed later when the
        // value is used to build SSLParameters)
        assertEquals("Getter should return the value supplied via setter", cipherList, cfg.getExcludedCipherSuites());

        // Setting the property to null should reset it to null
        cfg.setExcludedCipherSuites(null);
        assertNull("Setter with null should reset excludedCipherSuites to null", cfg.getExcludedCipherSuites());
    }
}
