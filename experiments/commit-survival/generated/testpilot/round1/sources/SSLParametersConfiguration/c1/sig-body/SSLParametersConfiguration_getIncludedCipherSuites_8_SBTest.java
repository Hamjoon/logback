package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedCipherSuites_8_SBTest {

    @Test
    public void testGetIncludedCipherSuites() {
        // Create a fresh configuration instance
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // By default the includedCipherSuites field should be null (or empty)
        assertNull("Default includedCipherSuites should be null", cfg.getIncludedCipherSuites());

        // Define a sample list of cipher suites
        String cipherList = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";

        // Set the cipher suites using the public setter (if present)
        // The class follows the typical bean pattern, so we use setIncludedCipherSuites
        cfg.setIncludedCipherSuites(cipherList);

        // Verify that the getter returns exactly what we set
        assertEquals("Getter should return the value set via setter", cipherList, cfg.getIncludedCipherSuites());

        // Also verify that trimming or extra whitespace is not introduced
        cfg.setIncludedCipherSuites("  " + cipherList + "  ");
        assertEquals("Getter should preserve whitespace as provided", "  " + cipherList + "  ", cfg.getIncludedCipherSuites());
    }
}
