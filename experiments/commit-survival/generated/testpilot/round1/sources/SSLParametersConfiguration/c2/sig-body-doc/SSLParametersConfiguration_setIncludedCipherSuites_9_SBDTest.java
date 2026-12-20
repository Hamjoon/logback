package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedCipherSuites_9_SBDTest {

    @Test
    public void testSetIncludedCipherSuites() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Normal, comma‑separated list
        String cipherList = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setIncludedCipherSuites(cipherList);
        String[] included = config.getIncludedCipherSuites();

        assertNotNull("Resulting array should not be null", included);
        assertEquals("Array length should match number of cipher suites", 2, included.length);
        assertEquals("First cipher suite should be trimmed correctly",
                "TLS_RSA_WITH_AES_128_CBC_SHA", included[0]);
        assertEquals("Second cipher suite should be trimmed correctly",
                "TLS_RSA_WITH_AES_256_CBC_SHA", included[1]);

        // 2. Null input should result in a null array
        config.setIncludedCipherSuites(null);
        assertNull("Array should be null when input string is null", config.getIncludedCipherSuites());
    }
}
