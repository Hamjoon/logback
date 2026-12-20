package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedCipherSuites_9_SDTest {

    @Test
    public void testSetIncludedCipherSuites() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Normal comma‑separated list with surrounding whitespace
        String csv = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setIncludedCipherSuites(csv);
        String[] expected = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        // Use the two‑argument overload to avoid compatibility issues with older JUnit versions
        assertArrayEquals(expected, config.getIncludedCipherSuites());

        // 2. Empty string should result in a null array (no suites configured)
        config.setIncludedCipherSuites("");
        assertNull("Empty input should clear the included cipher suites", config.getIncludedCipherSuites());

        // 3. Null input should also result in a null array
        config.setIncludedCipherSuites(null);
        assertNull("Null input should clear the included cipher suites", config.getIncludedCipherSuites());
    }
}
