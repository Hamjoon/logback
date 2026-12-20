package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_SDTest {

    @Test
    public void testGetExcludedCipherSuites() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // initially no value set → should return null
        assertNull("Expected null when no excluded cipher suites have been configured", cfg.getExcludedCipherSuites());

        // set a comma‑separated list with spaces; the implementation should trim spaces
        String input = "TLS_DHE_RSA_WITH_AES_256_CBC_SHA, TLS_RSA_WITH_AES_128_CBC_SHA";
        cfg.setExcludedCipherSuites(input);

        // the getter should return the same list without the spaces
        String expected = "TLS_DHE_RSA_WITH_AES_256_CBC_SHA,TLS_RSA_WITH_AES_128_CBC_SHA";
        assertEquals("Getter should return the trimmed, comma‑joined list", expected, cfg.getExcludedCipherSuites());

        // setting null should reset the value to null
        cfg.setExcludedCipherSuites(null);
        assertNull("Getter should return null after resetting with null", cfg.getExcludedCipherSuites());
    }
}
