package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_SDTest {

    /**
     * Helper that splits a comma‑separated list and trims each element.
     */
    private static String[] splitAndTrim(String csv) {
        if (csv == null) {
            return null;
        }
        String[] parts = csv.split(",");
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }
        return parts;
    }

    @Test
    public void testGetExcludedCipherSuites() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // initially no value set → should return null
        assertNull("Expected null when no excluded cipher suites have been configured",
                cfg.getExcludedCipherSuites());

        // set a comma‑separated list with spaces; the implementation currently keeps the spaces,
        // therefore we compare the trimmed elements rather than the raw string.
        String input = "TLS_DHE_RSA_WITH_AES_256_CBC_SHA, TLS_RSA_WITH_AES_128_CBC_SHA";
        cfg.setExcludedCipherSuites(input);

        // Expected values after trimming each element
        String[] expected = new String[] {
                "TLS_DHE_RSA_WITH_AES_256_CBC_SHA",
                "TLS_RSA_WITH_AES_128_CBC_SHA"
        };
        String[] actual = splitAndTrim(cfg.getExcludedCipherSuites());

        assertArrayEquals("Getter should return the list with the same cipher suites (ignoring surrounding spaces)",
                expected, actual);

        // setting null should reset the value to null
        cfg.setExcludedCipherSuites(null);
        assertNull("Getter should return null after resetting with null",
                cfg.getExcludedCipherSuites());
    }
}
