package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_STest {

    @Test
    public void testGetExcludedCipherSuites() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // 1. Default value should be null
        assertNull("Default excluded cipher suites should be null", cfg.getExcludedCipherSuites());

        // 2. Normal comma‑separated list
        cfg.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA");
        String[] suites = cfg.getExcludedCipherSuites();
        assertNotNull(suites);
        assertArrayEquals(new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        }, suites);

        // 3. Whitespace around entries must be trimmed
        cfg.setExcludedCipherSuites("  TLS_RSA_WITH_AES_128_CBC_SHA , TLS_RSA_WITH_AES_256_CBC_SHA  ");
        suites = cfg.getExcludedCipherSuites();
        assertArrayEquals(new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        }, suites);

        // 4. Null input should reset the value to null
        cfg.setExcludedCipherSuites(null);
        assertNull(cfg.getExcludedCipherSuites());
    }
}
