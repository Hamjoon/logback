package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_SDTest {

    @Test
    public void testGetExcludedCipherSuites() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. By default no cipher suites are excluded → getter should return null.
        assertNull("Default excluded cipher suites should be null", config.getExcludedCipherSuites());

        // 2. Set a comma‑separated list that contains whitespace.
        //    The implementation normalises the input (trims each token) and
        //    stores it as an array. The getter joins the array with commas
        //    (no spaces).
        String input = "TLS_DHE_RSA_WITH_AES_256_CBC_SHA, TLS_RSA_WITH_AES_128_GCM_SHA256";
        config.setExcludedCipherSuites(input);

        String expected = "TLS_DHE_RSA_WITH_AES_256_CBC_SHA,TLS_RSA_WITH_AES_128_GCM_SHA256";
        assertEquals("Getter should return a normalised, comma‑joined string",
                     expected, config.getExcludedCipherSuites());

        // 3. Setting a single value (no commas) should be returned unchanged.
        config.setExcludedCipherSuites("TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384");
        assertEquals("Single value should be returned as‑is",
                     "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384",
                     config.getExcludedCipherSuites());
    }
}
