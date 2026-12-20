package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedCipherSuites_11_SDTest {

    @Test
    public void testSetExcludedCipherSuites() {
        // Arrange
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Act
        cfg.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA");

        // Assert
        String[] expected = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };

        // The current implementation of SSLParametersConfiguration returns a single
        // comma‑separated String from getExcludedCipherSuites().  Split it and trim
        // the individual entries so we can compare the resulting array with the
        // expected one.
        String raw = cfg.getExcludedCipherSuites();
        assertNotNull("The excluded cipher suites string should not be null", raw);

        String[] actual = raw.split("\\s*,\\s*"); // split on commas, ignoring surrounding whitespace
        assertArrayEquals(
                "The excluded cipher suites should be split and trimmed correctly",
                expected,
                actual
        );
    }
}
