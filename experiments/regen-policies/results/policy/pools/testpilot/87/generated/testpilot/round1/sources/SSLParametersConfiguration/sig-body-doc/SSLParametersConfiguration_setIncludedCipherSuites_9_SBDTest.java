package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SSLParametersConfiguration#setIncludedCipherSuites(String)}.
 */
public class SSLParametersConfiguration_setIncludedCipherSuites_9_SBDTest {

    @Test
    public void testSetIncludedCipherSuites() {
        // Arrange
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Act
        cfg.setIncludedCipherSuites(" TLS_RSA_WITH_AES_128_CBC_SHA ,TLS_RSA_WITH_AES_256_CBC_SHA  ,  TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256 ");

        // Assert
        String[] result = cfg.getIncludedCipherSuites();

        // Verify that the array is not null and has the expected length
        assertNotNull("Resulting cipher suite array should not be null", result);
        assertEquals("There should be three cipher suites after splitting", 3, result.length);

        // Verify that each element is correctly trimmed
        assertArrayEquals(
                "Cipher suite strings should be trimmed and in the original order",
                new String[] {
                        "TLS_RSA_WITH_AES_128_CBC_SHA",
                        "TLS_RSA_WITH_AES_256_CBC_SHA",
                        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"
                },
                result
        );

        // Additionally, demonstrate Hamcrest matcher usage (optional but allowed)
        assertThat("Array content matches expected values", result,
                Matchers.arrayContaining(
                        "TLS_RSA_WITH_AES_128_CBC_SHA",
                        "TLS_RSA_WITH_AES_256_CBC_SHA",
                        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"
                ));
    }
}
