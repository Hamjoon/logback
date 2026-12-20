package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedCipherSuites_8_STest {

    @Test
    public void testGetIncludedCipherSuites() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Normal, comma‑separated list (spaces should be trimmed)
        String cipherList = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setIncludedCipherSuites(cipherList);
        String resultString = config.getIncludedCipherSuites();

        assertNotNull("Result should not be null for a non‑empty input", resultString);

        // Split on commas and trim surrounding whitespace to obtain the array representation
        String[] result = resultString.split("\\s*,\\s*");

        assertEquals("Result array length should match number of cipher suites", 2, result.length);
        assertEquals("First cipher suite should be trimmed correctly",
                "TLS_RSA_WITH_AES_128_CBC_SHA", result[0]);
        assertEquals("Second cipher suite should be trimmed correctly",
                "TLS_RSA_WITH_AES_256_CBC_SHA", result[1]);

        // 2. Empty string – the implementation should return null (as per OptionHelper behaviour)
        config.setIncludedCipherSuites("");
        resultString = config.getIncludedCipherSuites();
        assertNull("Result should be null for an empty input string", resultString);

        // 3. Null input – also should yield null
        config.setIncludedCipherSuites(null);
        resultString = config.getIncludedCipherSuites();
        assertNull("Result should be null when input is null", resultString);
    }
}
