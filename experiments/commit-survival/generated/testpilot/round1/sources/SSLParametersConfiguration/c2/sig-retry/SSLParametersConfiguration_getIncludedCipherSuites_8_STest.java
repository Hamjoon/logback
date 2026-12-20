package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedCipherSuites_8_STest {

    @Test
    public void testGetIncludedCipherSuites() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. By default no cipher suites are configured – the getter should return null.
        assertNull("Expected null when no cipher suites have been set", config.getIncludedCipherSuites());

        // 2. Set a simple, comma‑separated list and verify the getter returns exactly what was set.
        String simpleList = "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384";
        config.setIncludedCipherSuites(simpleList);
        assertEquals("Getter should return the exact string that was set", simpleList, config.getIncludedCipherSuites());

        // 3. Set a list that contains surrounding whitespace and verify that the getter
        //    returns a string that can be normalised (i.e. trimmed and split correctly).
        String listWithSpaces = " TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256 , TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384 ";
        config.setIncludedCipherSuites(listWithSpaces);

        // Expected normalised array of cipher suite names.
        String[] expected = new String[] {
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        };

        // The implementation returns the raw string (including the surrounding spaces).
        String result = config.getIncludedCipherSuites();
        assertNotNull("Result should not be null after setting a value with spaces", result);

        // Trim the whole result first, then split on commas while ignoring surrounding whitespace.
        String[] actual = result.trim().split("\\s*,\\s*");
        assertArrayEquals("Getter should return a normalisable, comma‑separated list", expected, actual);
    }
}
