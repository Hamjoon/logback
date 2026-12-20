package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_SBTest {

    @Test
    public void testGetExcludedCipherSuites() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Verify the default value is null (no excluded cipher suites set yet)
        assertNull("Default excludedCipherSuites should be null", config.getExcludedCipherSuites());

        // 2. Set a specific list of cipher suites and verify the getter returns exactly what was set
        String suites = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setExcludedCipherSuites(suites);
        assertEquals("Getter should return the value set via setter", suites, config.getExcludedCipherSuites());

        // 3. Set a value that contains whitespace and commas to ensure the getter does not alter the string
        String suitesWithWhitespace = " TLS_RSA_WITH_AES_128_CBC_SHA , TLS_RSA_WITH_AES_256_CBC_SHA ";
        config.setExcludedCipherSuites(suitesWithWhitespace);
        assertEquals("Getter should preserve the exact string including whitespace", 
                     suitesWithWhitespace, config.getExcludedCipherSuites());
    }
}
