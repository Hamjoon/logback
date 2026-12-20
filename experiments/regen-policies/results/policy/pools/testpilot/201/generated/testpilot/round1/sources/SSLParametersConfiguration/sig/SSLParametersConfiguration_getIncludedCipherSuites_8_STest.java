package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SSLParametersConfiguration#getIncludedCipherSuites()}.
 */
public class SSLParametersConfiguration_getIncludedCipherSuites_8_STest {

    @Test
    public void testGetIncludedCipherSuites() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. By default no cipher suites are configured → the method should return null.
        assertNull("Expected null when no cipher suites have been set", config.getIncludedCipherSuites());

        // 2. Set a comma‑separated list of cipher suites and verify that the getter
        //    returns a trimmed String[] with the expected values.
        String csv = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setIncludedCipherSuites(csv);

        String[] suites = config.getIncludedCipherSuites();
        assertNotNull("Expected a non‑null array after setting cipher suites", suites);
        assertEquals("Expected exactly two cipher suites", 2, suites.length);
        assertEquals("TLS_RSA_WITH_AES_128_CBC_SHA", suites[0]);
        assertEquals("TLS_RSA_WITH_AES_256_CBC_SHA", suites[1]);

        // 3. Verify that surrounding whitespace is stripped for each entry.
        config.setIncludedCipherSuites("  TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256  ,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384");
        suites = config.getIncludedCipherSuites();
        assertThat("Whitespace should be trimmed from each suite",
                suites,
                Matchers.arrayContaining(
                        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                        "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"));
    }
}
