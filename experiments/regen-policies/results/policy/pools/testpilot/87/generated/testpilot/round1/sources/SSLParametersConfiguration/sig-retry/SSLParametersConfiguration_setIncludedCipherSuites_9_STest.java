package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedCipherSuites_9_STest {

    @Test
    public void testSetIncludedCipherSuites() {
        // Arrange
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        String cipherSuites = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";

        // Act
        config.setIncludedCipherSuites(cipherSuites);

        // Assert
        String[] expected = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        // Use the overload without a custom message to avoid compilation issues with older JUnit versions
        assertArrayEquals(expected, config.getIncludedCipherSuites());
    }
}
