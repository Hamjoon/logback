package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedCipherSuites_8_SBDTest {

    @Test
    public void testGetIncludedCipherSuites() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Default value should be null
        assertNull("Default includedCipherSuites should be null", config.getIncludedCipherSuites());

        // 2. Single cipher suite
        String single = "TLS_DHE_RSA_WITH_AES_256_CBC_SHA";
        config.setIncludedCipherSuites(single);
        assertEquals("Getter should return the single suite that was set", single, config.getIncludedCipherSuites());

        // 3. Multiple cipher suites (including spaces)
        String multiple = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setIncludedCipherSuites(multiple);
        // The implementation stores the raw string, so we expect an exact match
        assertEquals("Getter should return the exact string set for multiple suites", multiple, config.getIncludedCipherSuites());

        // 4. Empty string
        config.setIncludedCipherSuites("");
        assertEquals("Empty string should be returned unchanged", "", config.getIncludedCipherSuites());

        // 5. Null again
        config.setIncludedCipherSuites(null);
        assertNull("Setting null should reset the value to null", config.getIncludedCipherSuites());
    }
}
