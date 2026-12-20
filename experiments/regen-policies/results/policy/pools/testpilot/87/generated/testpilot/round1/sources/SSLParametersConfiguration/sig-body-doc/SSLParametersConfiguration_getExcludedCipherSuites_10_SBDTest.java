package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_SBDTest {

    @Test
    public void testGetExcludedCipherSuites() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the excluded cipher suites string should be null.
        assertNull("Expected default excludedCipherSuites to be null", config.getExcludedCipherSuites());

        // Define a sample comma‑separated list of cipher suite names.
        String expected = "TLS_DHE_RSA_WITH_AES_256_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA";

        // Set the excluded cipher suites via the public setter.
        config.setExcludedCipherSuites(expected);

        // The getter should now return exactly the string that was set.
        assertEquals("Getter should return the value set by the setter", expected, config.getExcludedCipherSuites());
    }
}
