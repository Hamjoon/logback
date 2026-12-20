package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_STest {

    /**
     * Helper that converts the comma‑separated string returned by
     * {@link SSLParametersConfiguration#getExcludedCipherSuites()} into a trimmed
     * {@code String[]} for easy comparison.
     */
    private static String[] toArray(String csv) {
        if (csv == null) {
            return null;
        }
        // split on commas, trim each element and discard empty entries that may
        // appear because of leading/trailing commas or excessive whitespace
        return java.util.Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);
    }

    @Test
    public void testGetExcludedCipherSuites() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // 1. Default value should be null
        assertNull("Default excluded cipher suites should be null", cfg.getExcludedCipherSuites());

        // 2. Normal comma‑separated list
        cfg.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA");
        String[] suites = toArray(cfg.getExcludedCipherSuites());
        assertNotNull("Returned array must not be null after setting a value", suites);
        assertArrayEquals(new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        }, suites);

        // 3. Whitespace around entries must be trimmed
        cfg.setExcludedCipherSuites("  TLS_RSA_WITH_AES_128_CBC_SHA , TLS_RSA_WITH_AES_256_CBC_SHA  ");
        suites = toArray(cfg.getExcludedCipherSuites());
        assertArrayEquals(new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        }, suites);

        // 4. Null input should reset the value to null
        cfg.setExcludedCipherSuites(null);
        assertNull("Setting null should reset the property to null", cfg.getExcludedCipherSuites());
    }
}
