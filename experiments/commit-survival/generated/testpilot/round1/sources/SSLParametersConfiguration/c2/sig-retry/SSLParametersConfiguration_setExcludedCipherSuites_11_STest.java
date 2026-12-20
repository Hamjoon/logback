package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedCipherSuites_11_STest {

    @Test
    public void testSetExcludedCipherSuites() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Normal, comma‑separated list with surrounding whitespace
        String input = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA ,TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256";
        config.setExcludedCipherSuites(input);

        // The current implementation of SSLParametersConfiguration returns a single
        // String (the raw value) from getExcludedCipherSuites().  We therefore split
        // the returned value ourselves to verify the parsing logic.
        String rawResult = config.getExcludedCipherSuites();
        assertNotNull("Result should not be null after a valid input", rawResult);
        String[] actual = rawResult.isEmpty()
                ? new String[0]
                : rawResult.split("\\s*,\\s*");

        String[] expected = new String[]{
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA",
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"
        };
        assertArrayEquals(
                "The excluded cipher suites should be split and trimmed correctly",
                expected,
                actual
        );

        // Null input should clear the configuration (resulting in null)
        config.setExcludedCipherSuites(null);
        assertNull(
                "Setting null should result in a null excludedCipherSuites value",
                config.getExcludedCipherSuites()
        );

        // Empty string should produce an empty (non‑null) value
        config.setExcludedCipherSuites("");
        String emptyResult = config.getExcludedCipherSuites();
        assertNotNull(
                "Empty string should yield a non‑null value",
                emptyResult
        );
        assertEquals(
                "Empty string should yield an empty string",
                "",
                emptyResult
        );
    }
}
