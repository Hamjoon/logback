package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_SDTest {

    @Test
    public void testGetExcludedCipherSuites() {
        // 1. When no value has been set the getter should return null.
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        assertNull("Expected null when excludedCipherSuites is not configured", cfg.getExcludedCipherSuites());

        // 2. Set a comma‑separated list (including spaces) and verify the getter normalises it.
        String input = "TLS_DHE_RSA_WITH_AES_256_CBC_SHA, TLS_RSA_WITH_AES_128_CBC_SHA ,TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384";
        cfg.setExcludedCipherSuites(input);

        // The implementation trims whitespace around each token and joins them with commas.
        String expected = "TLS_DHE_RSA_WITH_AES_256_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA,TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384";
        assertEquals("Getter should return a comma‑separated list without surrounding spaces", expected, cfg.getExcludedCipherSuites());
    }
}
