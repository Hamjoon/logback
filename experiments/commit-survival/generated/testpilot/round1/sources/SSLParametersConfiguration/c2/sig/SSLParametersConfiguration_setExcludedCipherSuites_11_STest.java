package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedCipherSuites_11_STest {

    @Test
    public void testSetExcludedCipherSuites() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Normal, comma‑separated list with surrounding whitespace
        String input = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA ,TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256";
        config.setExcludedCipherSuites(input);
        String[] expected = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA",
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"
        };
        assertArrayEquals("The excluded cipher suites should be split and trimmed correctly",
                expected, config.getExcludedCipherSuites());

        // Null input should clear the configuration (resulting in null)
        config.setExcludedCipherSuites(null);
        assertNull("Setting null should result in a null excludedCipherSuites array",
                config.getExcludedCipherSuites());

        // Empty string should produce an empty (non‑null) array
        config.setExcludedCipherSuites("");
        String[] emptyResult = config.getExcludedCipherSuites();
        assertNotNull("Empty string should yield a non‑null array", emptyResult);
        assertEquals("Empty string should yield an array of length 0", 0, emptyResult.length);
    }
}
