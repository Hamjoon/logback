package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedCipherSuites_11_SDTest {

    @Test
    public void testSetExcludedCipherSuites() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // 1. Normal comma‑separated list – values should be trimmed and stored
        String list = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        cfg.setExcludedCipherSuites(list);
        String[] result = cfg.getExcludedCipherSuites();
        assertNotNull("Resulting array must not be null", result);
        assertEquals("Exactly two cipher suites expected", 2, result.length);
        assertEquals("First cipher suite not trimmed correctly",
                "TLS_RSA_WITH_AES_128_CBC_SHA", result[0]);
        assertEquals("Second cipher suite not trimmed correctly",
                "TLS_RSA_WITH_AES_256_CBC_SHA", result[1]);

        // 2. Empty or whitespace‑only entries should be ignored (implementation uses OptionHelper)
        cfg.setExcludedCipherSuites("  TLS_RSA_WITH_AES_128_CBC_SHA  , ,TLS_RSA_WITH_AES_256_CBC_SHA,   ");
        result = cfg.getExcludedCipherSuites();
        assertNotNull("Resulting array must not be null after whitespace handling", result);
        assertEquals("Whitespace and empty entries should be ignored", 2, result.length);
        assertEquals("First trimmed value after whitespace handling",
                "TLS_RSA_WITH_AES_128_CBC_SHA", result[0]);
        assertEquals("Second trimmed value after whitespace handling",
                "TLS_RSA_WITH_AES_256_CBC_SHA", result[1]);

        // 3. Null input should clear the configuration (set to null)
        cfg.setExcludedCipherSuites(null);
        assertNull("Null input must result in a null excludedCipherSuites array", cfg.getExcludedCipherSuites());
    }
}
