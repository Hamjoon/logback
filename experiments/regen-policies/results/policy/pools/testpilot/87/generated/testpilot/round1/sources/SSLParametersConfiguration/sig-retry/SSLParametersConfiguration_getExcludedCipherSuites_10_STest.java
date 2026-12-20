package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_STest {

    @Test
    public void testGetExcludedCipherSuites() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no cipher suites are excluded.
        // The underlying implementation returns null when nothing has been set.
        assertNull("Expected null when no excluded cipher suites have been set",
                config.getExcludedCipherSuites());

        // Set a comma‑separated list of cipher suites and verify the getter returns a trimmed array.
        String csv = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setExcludedCipherSuites(csv);
        String[] expected = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        assertArrayEquals("The excluded cipher suites should be split and trimmed correctly",
                expected, config.getExcludedCipherSuitesArray());

        // Verify that surrounding whitespace is ignored for each token.
        String csvWithSpaces = "  TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256  ,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384 ";
        config.setExcludedCipherSuites(csvWithSpaces);
        String[] expected2 = new String[] {
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        };
        assertArrayEquals("Whitespace around tokens should be trimmed",
                expected2, config.getExcludedCipherSuitesArray());

        // An empty string should result in an empty array (not null).
        config.setExcludedCipherSuites("");
        assertNotNull("Empty string should yield a non‑null (empty) array",
                config.getExcludedCipherSuitesArray());
        assertEquals("Empty string should yield an empty array",
                0, config.getExcludedCipherSuitesArray().length);
    }
}
