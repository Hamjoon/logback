package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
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
        assertArrayEquals("The excluded cipher suites should be split and trimmed correctly",
                expected, cfg.getExcludedCipherSuites());
    }
}
