package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedCipherSuites_9_STest {

    @Test
    public void testSetIncludedCipherSuites() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Normal comma‑separated list should be split and trimmed
        String cipherList = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setIncludedCipherSuites(cipherList);
        String[] expected = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        // Use the overload without a message to stay compatible with older JUnit versions
        assertArrayEquals(expected, config.getIncludedCipherSuites());

        // Empty string should clear the configuration (null)
        config.setIncludedCipherSuites("");
        assertNull("Empty string should result in null includedCipherSuites",
                config.getIncludedCipherSuites());

        // Null input should also result in null
        config.setIncludedCipherSuites(null);
        assertNull("Null input should result in null includedCipherSuites",
                config.getIncludedCipherSuites());
    }
}
