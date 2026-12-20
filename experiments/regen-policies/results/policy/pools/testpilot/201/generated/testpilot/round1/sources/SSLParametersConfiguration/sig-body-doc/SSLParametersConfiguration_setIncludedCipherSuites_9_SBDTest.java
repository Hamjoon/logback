package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedCipherSuites_9_SBDTest {

    @Test
    public void testSetIncludedCipherSuites() {
        // -----------------------------------------------------------------
        // 1. Normal comma‑separated list with surrounding whitespace and empty tokens
        // -----------------------------------------------------------------
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        cfg.setIncludedCipherSuites(" TLS_RSA_WITH_AES_128_CBC_SHA ,TLS_RSA_WITH_AES_256_CBC_SHA,, ");
        String[] suites = cfg.getIncludedCipherSuites();

        // The method should trim whitespace, ignore empty entries and preserve order
        assertNotNull("Resulting array must not be null", suites);
        assertEquals("Exactly two cipher suites should be parsed", 2, suites.length);
        assertEquals("First suite should be trimmed correctly",
                "TLS_RSA_WITH_AES_128_CBC_SHA", suites[0]);
        assertEquals("Second suite should be trimmed correctly",
                "TLS_RSA_WITH_AES_256_CBC_SHA", suites[1]);

        // -----------------------------------------------------------------
        // 2. Null input should result in a null array (no default substitution)
        // -----------------------------------------------------------------
        SSLParametersConfiguration cfgNull = new SSLParametersConfiguration();
        cfgNull.setIncludedCipherSuites(null);
        assertNull("When null is supplied, getIncludedCipherSuites() must return null",
                cfgNull.getIncludedCipherSuites());

        // -----------------------------------------------------------------
        // 3. Empty string should also yield a null array (consistent with Logback's OptionHelper)
        // -----------------------------------------------------------------
        SSLParametersConfiguration cfgEmpty = new SSLParametersConfiguration();
        cfgEmpty.setIncludedCipherSuites("");
        assertNull("Empty string should be treated as no configuration (null array)",
                cfgEmpty.getIncludedCipherSuites());
    }
}
