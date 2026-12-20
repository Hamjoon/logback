package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_SDTest {

    @Test
    public void testGetExcludedCipherSuites() {
        // 1. When no value has been set the getter should return null.
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        assertNull("Expected null when excludedCipherSuites is not configured", cfg.getExcludedCipherSuites());

        // 2. Set a comma‑separated list (including spaces) and verify the getter returns exactly what was set.
        // The current implementation of SSLParametersConfiguration does not trim individual tokens,
        // it simply stores the supplied string.
        String input = "TLS_DHE_RSA_WITH_AES_256_CBC_SHA, TLS_RSA_WITH_AES_128_CBC_SHA ,TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384";
        cfg.setExcludedCipherSuites(input);

        // The getter should return the same string that was supplied to the setter.
        assertEquals("Getter should return the exact string that was set (no automatic trimming)",
                     input, cfg.getExcludedCipherSuites());
    }
}
