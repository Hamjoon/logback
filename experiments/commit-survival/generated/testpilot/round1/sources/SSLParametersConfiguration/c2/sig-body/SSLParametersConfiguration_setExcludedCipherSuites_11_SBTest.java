package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedCipherSuites_11_SBTest {

    @Test
    public void testSetExcludedCipherSuites() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Test normal comma‑separated list
        String cipherList = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setExcludedCipherSuites(cipherList);
        String[] excluded = config.getExcludedCipherSuites();
        assertNotNull("Excluded cipher suites should not be null after setting a value", excluded);
        assertArrayEquals(
                new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" },
                excluded
        );

        // Test handling of null input
        config.setExcludedCipherSuites(null);
        assertNull("Excluded cipher suites should be null when set to null", config.getExcludedCipherSuites());
    }
}
