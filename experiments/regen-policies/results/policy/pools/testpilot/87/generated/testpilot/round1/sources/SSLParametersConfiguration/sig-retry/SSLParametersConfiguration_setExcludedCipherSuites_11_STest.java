package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedCipherSuites_11_STest {

    @Test
    public void testSetExcludedCipherSuites() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // 1. Normal comma‑separated list with surrounding spaces
        String input = " TLS_RSA_WITH_AES_128_CBC_SHA ,TLS_RSA_WITH_AES_256_CBC_SHA  ,  TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256 ";
        cfg.setExcludedCipherSuites(input);

        // Use the public getter – it returns a String[] with the parsed values
        String[] result = cfg.getExcludedCipherSuites();

        // Expected array – trimmed values, order preserved
        String[] expected = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA",
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"
        };
        assertArrayEquals(
                "The excluded cipher suites should be parsed and trimmed correctly",
                expected,
                result
        );

        // 2. Null input should clear the configuration (field becomes null)
        cfg.setExcludedCipherSuites(null);
        assertNull(
                "Setting null should clear the excludedCipherSuites field",
                cfg.getExcludedCipherSuites()
        );
    }
}
