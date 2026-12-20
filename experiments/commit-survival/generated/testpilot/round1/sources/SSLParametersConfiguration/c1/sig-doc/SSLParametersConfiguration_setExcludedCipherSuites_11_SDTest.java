package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedCipherSuites_11_SDTest {

    @Test
    public void testSetExcludedCipherSuites() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Normal comma‑separated list – expect trimmed values in the same order
        String normalInput = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setExcludedCipherSuites(normalInput);
        String[] normalResult = config.getExcludedCipherSuites();

        assertNotNull("Result should not be null for a non‑null input", normalResult);
        assertEquals("Should contain two cipher suite entries", 2, normalResult.length);
        assertEquals("First cipher suite should be trimmed correctly",
                "TLS_RSA_WITH_AES_128_CBC_SHA", normalResult[0]);
        assertEquals("Second cipher suite should be trimmed correctly",
                "TLS_RSA_WITH_AES_256_CBC_SHA", normalResult[1]);

        // 2. Null input – the configuration should reset to null
        config.setExcludedCipherSuites(null);
        assertNull("Result should be null after setting null", config.getExcludedCipherSuites());

        // 3. Empty string – should result in an empty (non‑null) array
        config.setExcludedCipherSuites("");
        String[] emptyResult = config.getExcludedCipherSuites();

        assertNotNull("Result should not be null for empty string", emptyResult);
        assertEquals("Empty string should produce an empty array", 0, emptyResult.length);
    }
}
