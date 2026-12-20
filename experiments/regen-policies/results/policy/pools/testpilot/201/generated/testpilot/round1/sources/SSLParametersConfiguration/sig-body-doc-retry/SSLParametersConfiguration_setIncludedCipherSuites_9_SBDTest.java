package ch.qos.logback.core.net.ssl;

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
        String raw = cfg.getIncludedCipherSuites();   // returns a String in this version

        // The method should trim whitespace, ignore empty entries and preserve order
        assertNotNull("Resulting string must not be null", raw);

        // Split the returned string on commas (the implementation already removed empty tokens)
        String[] suites = raw.split("\\s*,\\s*");
        assertEquals("Exactly two cipher suites should be parsed", 2, suites.length);
        assertEquals("First suite should be trimmed correctly",
                "TLS_RSA_WITH_AES_128_CBC_SHA", suites[0]);
        assertEquals("Second suite should be trimmed correctly",
                "TLS_RSA_WITH_AES_256_CBC_SHA", suites[1]);

        // -----------------------------------------------------------------
        // 2. Null input should result in a null string (no default substitution)
        // -----------------------------------------------------------------
        SSLParametersConfiguration cfgNull = new SSLParametersConfiguration();
        cfgNull.setIncludedCipherSuites(null);
        assertNull("When null is supplied, getIncludedCipherSuites() must return null",
                cfgNull.getIncludedCipherSuites());

        // -----------------------------------------------------------------
        // 3. Empty string should also yield a null string (consistent with Logback's OptionHelper)
        // -----------------------------------------------------------------
        SSLParametersConfiguration cfgEmpty = new SSLParametersConfiguration();
        cfgEmpty.setIncludedCipherSuites("");
        assertNull("Empty string should be treated as no configuration (null result)",
                cfgEmpty.getIncludedCipherSuites());
    }
}
