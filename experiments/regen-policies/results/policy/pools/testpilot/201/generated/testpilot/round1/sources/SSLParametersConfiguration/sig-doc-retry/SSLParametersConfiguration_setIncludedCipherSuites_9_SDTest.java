package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedCipherSuites_9_SDTest {

    @Test
    public void testSetIncludedCipherSuites() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // First, a normal comma‑separated list without extra whitespace
        cfg.setIncludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA");
        String suites = cfg.getIncludedCipherSuites();
        assertNotNull("Included cipher suites should not be null", suites);
        assertEquals(
                "Cipher suites string should be unchanged",
                "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA",
                suites);

        // Now, a list that contains surrounding whitespace and spaces around commas
        cfg.setIncludedCipherSuites("  TLS_RSA_WITH_AES_128_CBC_SHA  ,  TLS_RSA_WITH_AES_256_CBC_SHA  ");
        suites = cfg.getIncludedCipherSuites();
        assertNotNull("Included cipher suites should not be null after re‑setting", suites);
        assertEquals(
                "Whitespace should be trimmed and commas normalised",
                "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA",
                suites);
    }
}
