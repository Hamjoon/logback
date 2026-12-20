package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedCipherSuites_11_SBDTest {

    @Test
    public void testSetExcludedCipherSuites() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Normal comma‑separated list with spaces – should be trimmed and split correctly
        String cipherList = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        cfg.setExcludedCipherSuites(cipherList);
        // The configuration stores the value as a single comma‑separated string without spaces
        String expected = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";
        assertEquals("Cipher suites should be split and trimmed correctly",
                expected, cfg.getExcludedCipherSuites());

        // Null input – the getter should return null
        cfg.setExcludedCipherSuites(null);
        assertNull("Getter should return null when null is set", cfg.getExcludedCipherSuites());

        // Empty string – should result in an empty string (no cipher suites)
        cfg.setExcludedCipherSuites("");
        assertEquals("Empty string should produce an empty string",
                "", cfg.getExcludedCipherSuites());
    }
}
