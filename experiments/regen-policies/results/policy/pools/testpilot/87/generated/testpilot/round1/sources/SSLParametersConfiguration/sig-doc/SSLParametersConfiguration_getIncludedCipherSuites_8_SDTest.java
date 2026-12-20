package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedCipherSuites_8_SDTest {

    @Test
    public void testGetIncludedCipherSuites() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. By default no cipher suites are configured – the getter should return null.
        assertNull("Expected no included cipher suites by default", config.getIncludedCipherSuites());

        // 2. Set a known comma‑separated list of cipher suites.
        String expected = "TLS_DHE_RSA_WITH_AES_256_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA";
        config.setIncludedCipherSuites(expected);

        // 3. The getter must return exactly the string that was set.
        assertEquals("The getter should return the value supplied via the setter",
                     expected, config.getIncludedCipherSuites());
    }
}
