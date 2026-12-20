package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedCipherSuites_11_SDTest {

    @Test
    public void testSetExcludedCipherSuites() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // 1. Normal comma‑separated list – values should be trimmed and stored
        String list = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        cfg.setExcludedCipherSuites(list);
        String result = cfg.getExcludedCipherSuites();
        assertNotNull("Resulting string must not be null", result);
        // the implementation should join the trimmed values with a single comma
        assertEquals("TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA", result);

        // 2. Empty or whitespace‑only entries should be ignored (implementation uses OptionHelper)
        cfg.setExcludedCipherSuites("  TLS_RSA_WITH_AES_128_CBC_SHA  , ,TLS_RSA_WITH_AES_256_CBC_SHA,   ");
        result = cfg.getExcludedCipherSuites();
        assertNotNull("Resulting string must not be null after whitespace handling", result);
        // again only the two trimmed values should remain, separated by a single comma
        assertEquals("TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA", result);

        // 3. Null input should clear the configuration (set to null)
        cfg.setExcludedCipherSuites(null);
        assertNull("Null input must result in a null excludedCipherSuites string", cfg.getExcludedCipherSuites());
    }
}
