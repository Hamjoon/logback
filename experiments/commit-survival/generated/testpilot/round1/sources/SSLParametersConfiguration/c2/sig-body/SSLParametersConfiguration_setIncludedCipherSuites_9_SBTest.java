package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedCipherSuites_9_SBTest {

    @Test
    public void testSetIncludedCipherSuites() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // initially no cipher suites are configured
        assertNull("Expected no included cipher suites before any call", config.getIncludedCipherSuites());

        // set a comma‑separated list and verify it is parsed correctly
        String cipherList = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setIncludedCipherSuites(cipherList);
        String[] included = config.getIncludedCipherSuites();
        assertNotNull("Included cipher suites should not be null after setting a value", included);
        assertEquals("Expected two cipher suites after parsing the list", 2, included.length);
        assertArrayEquals(
                new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" },
                included
        );

        // set a single value with surrounding whitespace – whitespace should be trimmed
        config.setIncludedCipherSuites("  TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256  ");
        included = config.getIncludedCipherSuites();
        assertEquals("Expected a single cipher suite after setting a single value", 1, included.length);
        assertEquals("TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", included[0]);

        // setting null should clear the configuration (returning null from the getter)
        config.setIncludedCipherSuites(null);
        assertNull("Included cipher suites should be null after setting null", config.getIncludedCipherSuites());
    }
}
