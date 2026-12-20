package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_SBTest {

    @Test
    public void testGetExcludedCipherSuites() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the excludedCipherSuites property should be null.
        assertNull("Default excludedCipherSuites should be null", config.getExcludedCipherSuites());

        // Set a non‑empty list of cipher suites and verify the getter returns it unchanged.
        String suites = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setExcludedCipherSuites(suites);
        assertEquals("Getter should return the value set via setter", suites, config.getExcludedCipherSuites());

        // Setting an empty string should be reflected exactly.
        config.setExcludedCipherSuites("");
        assertEquals("Getter should return empty string when set to empty", "", config.getExcludedCipherSuites());
    }
}
