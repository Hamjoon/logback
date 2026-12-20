package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SSLParametersConfiguration_setIncludedCipherSuites_9_SDTest {

    @Test
    public void testSetIncludedCipherSuites() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Normal, comma‑separated list with surrounding whitespace
        String input = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        cfg.setIncludedCipherSuites(input);
        String[] expected = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        assertArrayEquals(expected, cfg.getIncludedCipherSuites(),
                "The included cipher suites should be split and trimmed correctly");

        // Null input should clear the configuration (resulting in a null array)
        cfg.setIncludedCipherSuites(null);
        assertNull(cfg.getIncludedCipherSuites(),
                "A null argument should reset the included cipher suites to null");
    }
}
