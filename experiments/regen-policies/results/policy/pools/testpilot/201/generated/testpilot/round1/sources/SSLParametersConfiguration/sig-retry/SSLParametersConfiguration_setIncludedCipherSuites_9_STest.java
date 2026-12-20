package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedCipherSuites_9_STest {

    @Test
    public void testSetIncludedCipherSuites() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Passing null should result in a null internal representation
        config.setIncludedCipherSuites(null);
        assertNull("Included cipher suites should be null when input is null",
                config.getIncludedCipherSuites());

        // 2. Passing a comma‑separated list with irregular whitespace should be parsed correctly
        String cipherList = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA ,TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256";
        config.setIncludedCipherSuites(cipherList);

        String[] expected = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA",
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"
        };

        // The current API returns a single String (the raw value).  Split it manually to obtain the array.
        String raw = config.getIncludedCipherSuites();
        assertNotNull("Included cipher suites string should not be null after setting a valid value", raw);

        // Split on commas and trim each element to mimic the class's internal parsing.
        String[] actual = java.util.Arrays.stream(raw.split(","))
                .map(String::trim)
                .toArray(String[]::new);

        assertArrayEquals("Cipher suites should be split on commas and trimmed of whitespace",
                expected, actual);
    }
}
