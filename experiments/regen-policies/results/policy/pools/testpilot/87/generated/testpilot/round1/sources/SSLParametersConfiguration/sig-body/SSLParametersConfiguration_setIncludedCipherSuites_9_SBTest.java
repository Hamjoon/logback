package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedCipherSuites_9_SBTest {

    @Test
    public void testSetIncludedCipherSuites() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Verify that a non‑null, comma‑separated list is stored and parsed correctly
        String cipherList = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setIncludedCipherSuites(cipherList);
        String[] included = config.getIncludedCipherSuites();

        assertNotNull("Included cipher suites should not be null after setting a value", included);
        assertArrayEquals(
                "The parsed cipher suite array does not match the expected values",
                new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" },
                included
        );

        // Verify that setting the property to null clears the configuration
        config.setIncludedCipherSuites(null);
        assertNull("Included cipher suites should be null after setting null", config.getIncludedCipherSuites());
    }
}
